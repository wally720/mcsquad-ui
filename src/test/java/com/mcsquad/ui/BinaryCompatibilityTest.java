package com.mcsquad.ui;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.attribute.InnerClassInfo;
import java.lang.classfile.constantpool.ClassEntry;
import java.lang.reflect.AccessFlag;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.jar.JarFile;
import java.util.function.Function;

import org.junit.jupiter.api.Test;

import static java.lang.classfile.Attributes.innerClasses;
import static java.lang.classfile.Attributes.permittedSubclasses;
import static java.lang.reflect.AccessFlag.*;
import static org.junit.jupiter.api.Assertions.*;

class BinaryCompatibilityTest {
    private static final String PREFIX = "com/mcsquad/ui/";
    private static final String STUDIO = PREFIX + "client/Studio";
    private static final ClassFile CLASS_FILE = ClassFile.of();

    @Test
    void preservesReleasedApi() throws IOException {
        var archived = readRelease("mcsquad-ui-1.2.0.jar");
        var problems = compatibilityProblems(readRelease("mcsquad-ui-1.0.1.jar"),
                name -> Optional.ofNullable(archived.get(name)));
        assertTrue(problems.isEmpty(), () -> String.join("\n", problems));
    }

    @Test
    void changesOnlyTheStudioLayerRegistrationDescriptor() throws IOException {
        var archived = readRelease("mcsquad-ui-1.2.0.jar");
        var oldRegister = new Member("register", "(Lnet/neoforged/neoforge/client/event/RegisterGuiLayersEvent;)V");
        var newRegister = new Member("register", "(Lnet/neoforged/neoforge/client/event/RegisterHudLayersEvent;)V");

        assertEquals(List.of(STUDIO + "." + oldRegister + ": missing descriptor"),
                compatibilityProblems(archived, BinaryCompatibilityTest::readCandidate));

        var archivedStudio = members(Map.of(STUDIO, Optional.of(archived.get(STUDIO))));
        var currentStudio = members(Map.of(STUDIO, readCandidate(STUDIO)));
        assertPublicStatic(archivedStudio, oldRegister);
        assertFalse(archivedStudio.containsKey(newRegister), () -> "Unexpected archived Studio." + newRegister);
        assertPublicStatic(currentStudio, newRegister);
    }

    private static void assertPublicStatic(Map<Member, Set<AccessFlag>> declared, Member member) {
        assertTrue(declared.getOrDefault(member, Set.of()).containsAll(Set.of(PUBLIC, STATIC)),
                () -> "Expected a public static Studio." + member);
    }

    private static Map<String, ClassModel> readRelease(String fileName) throws IOException {
        var released = new HashMap<String, ClassModel>();
        try (var jar = new JarFile(Path.of("artifacts", fileName).toFile())) {
            for (var entry : jar.stream().filter(e -> e.getName().startsWith(PREFIX)
                    && e.getName().endsWith(".class")).toList()) {
                try (var bytes = jar.getInputStream(entry)) {
                    var model = CLASS_FILE.parse(bytes.readAllBytes());
                    released.put(model.thisClass().asInternalName(), model);
                }
            }
        }
        return released;
    }

    private static List<String> compatibilityProblems(Map<String, ClassModel> released,
            Function<String, Optional<ClassModel>> lookup) {
        var candidate = new HashMap<String, Optional<ClassModel>>();
        var api = released.keySet().stream()
                .filter(name -> isApi(released, name)).sorted().toList();
        assertFalse(api.isEmpty(), "No API classes found in the release JAR");

        var problems = new ArrayList<String>();
        for (String name : api) {
            var before = released.get(name);
            var after = candidate.computeIfAbsent(name, lookup);
            if (after.isEmpty()) {
                problems.add(name + ": missing class");
                continue;
            }
            var oldHierarchy = hierarchy(before, n -> Optional.ofNullable(released.get(n)));
            var newHierarchy = hierarchy(after.get(), n -> candidate.computeIfAbsent(n, lookup));
            compareClass(before, after.get(), problems);
            for (String parent : oldHierarchy.keySet()) {
                if (!parent.equals(name) && (!released.containsKey(parent) || isApi(released, parent))
                        && !newHierarchy.containsKey(parent)) {
                    problems.add(name + ": no longer a subtype of " + parent);
                }
            }
            compareMembers(before, members(oldHierarchy), members(newHierarchy), problems);
        }
        return problems;
    }

    private static Optional<ClassModel> readCandidate(String name) {
        try (var bytes = BinaryCompatibilityTest.class.getResourceAsStream("/" + name + ".class")) {
            return bytes == null ? Optional.empty() : Optional.of(CLASS_FILE.parse(bytes.readAllBytes()));
        } catch (IOException e) {
            throw new UncheckedIOException(name, e);
        }
    }

    private static Optional<InnerClassInfo> nesting(ClassModel type) {
        return type.findAttribute(innerClasses()).stream()
                .flatMap(attribute -> attribute.classes().stream())
                .filter(info -> info.innerClass().equals(type.thisClass())).findFirst();
    }

    private static boolean isApi(Map<String, ClassModel> classes, String name) {
        var type = classes.get(name);
        return nesting(type).map(info -> visibility(info.flags()) > 0
                        && info.outerClass().map(ClassEntry::asInternalName)
                        .filter(classes::containsKey).map(outer -> isApi(classes, outer)).orElse(false))
                .orElseGet(() -> type.flags().has(PUBLIC));
    }

    private static int visibility(Set<AccessFlag> flags) {
        if (flags.contains(PUBLIC)) return 2;
        if (flags.contains(PROTECTED)) return 1;
        return 0;
    }

    private static void compareClass(ClassModel before, ClassModel after, List<String> problems) {
        String name = before.thisClass().asInternalName();
        var oldFlags = before.flags().flags();
        var newFlags = after.flags().flags();
        if (visibility(newFlags) < visibility(oldFlags)) problems.add(name + ": narrowed JVM access");
        for (var flag : List.of(INTERFACE, ANNOTATION, ENUM)) {
            if (oldFlags.contains(flag) != newFlags.contains(flag)) problems.add(name + ": changed " + flag);
        }
        for (var flag : List.of(FINAL, ABSTRACT)) {
            if (!oldFlags.contains(flag) && newFlags.contains(flag)) problems.add(name + ": became " + flag);
        }
        if (before.findAttribute(permittedSubclasses()).isEmpty()
                && after.findAttribute(permittedSubclasses()).isPresent()) {
            problems.add(name + ": became sealed");
        }
        var oldNesting = nesting(before);
        var newNesting = nesting(after);
        if (oldNesting.isPresent() && (newNesting.isEmpty()
                || visibility(newNesting.get().flags()) < visibility(oldNesting.get().flags())
                || oldNesting.get().has(STATIC) != newNesting.get().has(STATIC))) {
            problems.add(name + ": changed nested type access or static flag");
        }
    }

    private static Map<String, Optional<ClassModel>> hierarchy(ClassModel type,
            Function<String, Optional<ClassModel>> lookup) {
        var result = new LinkedHashMap<String, Optional<ClassModel>>();
        addParents(type.thisClass().asInternalName(), Optional.of(type), lookup, result);
        return result;
    }

    private static void addParents(String name, Optional<ClassModel> type,
            Function<String, Optional<ClassModel>> lookup,
            Map<String, Optional<ClassModel>> hierarchy) {
        if (hierarchy.putIfAbsent(name, type) != null || type.isEmpty()) return;
        var model = type.get();
        var parents = new ArrayList<ClassEntry>();
        model.superclass().ifPresent(parents::add);
        parents.addAll(model.interfaces());
        for (var parent : parents) {
            String parentName = parent.asInternalName();
            // External parents are opaque: preserve their links without loading their dependencies.
            addParents(parentName, parentName.startsWith(PREFIX) ? lookup.apply(parentName)
                    : Optional.empty(), lookup, hierarchy);
        }
    }

    private record Member(String name, String descriptor) {
        boolean method() {
            return descriptor.startsWith("(");
        }

        @Override
        public String toString() {
            return name + " " + descriptor;
        }
    }

    private static Map<Member, Set<AccessFlag>> members(Map<String, Optional<ClassModel>> hierarchy) {
        var members = new LinkedHashMap<Member, Set<AccessFlag>>();
        var types = hierarchy.values().stream().flatMap(Optional::stream).toList();
        var root = types.getFirst();
        // Class methods take precedence over interface methods during linkage.
        for (var type : types.stream().sorted(java.util.Comparator.comparing(
                t -> t != root && t.flags().has(INTERFACE))).toList()) {
            boolean owner = type == root;
            for (var field : type.fields()) {
                members.putIfAbsent(new Member(field.fieldName().stringValue(), field.fieldType().stringValue()),
                        field.flags().flags());
            }
            for (var method : type.methods()) {
                String name = method.methodName().stringValue();
                var flags = method.flags().flags();
                if (name.equals("<clinit>")) continue;
                if (!owner && (name.equals("<init>")
                        || (type.flags().has(INTERFACE) && (flags.contains(STATIC) || flags.contains(PRIVATE))))) continue;
                members.putIfAbsent(new Member(name, method.methodType().stringValue()), flags);
            }
        }
        return members;
    }

    private static void compareMembers(ClassModel type, Map<Member, Set<AccessFlag>> before,
            Map<Member, Set<AccessFlag>> after, List<String> problems) {
        String name = type.thisClass().asInternalName();
        for (var entry : before.entrySet()) {
            var oldFlags = entry.getValue();
            if (visibility(oldFlags) == 0) continue;
            var newFlags = after.get(entry.getKey());
            String member = name + "." + entry.getKey();
            if (newFlags == null) {
                problems.add(member + ": missing descriptor");
                continue;
            }
            if (visibility(newFlags) < visibility(oldFlags)) problems.add(member + ": narrowed access");
            if (oldFlags.contains(STATIC) != newFlags.contains(STATIC)) problems.add(member + ": changed static flag");
            for (var flag : List.of(FINAL, ABSTRACT)) {
                if (!oldFlags.contains(flag) && newFlags.contains(flag)) problems.add(member + ": became " + flag);
            }
        }
        if (type.flags().has(FINAL) || type.findAttribute(permittedSubclasses()).isPresent()) return;
        for (var entry : after.entrySet()) {
            var flags = entry.getValue();
            if (entry.getKey().method() && visibility(flags) > 0 && !flags.contains(STATIC)
                    && (flags.contains(FINAL) || flags.contains(ABSTRACT))
                    && visibility(before.getOrDefault(entry.getKey(), Set.of())) == 0) {
                problems.add(name + "." + entry.getKey() + ": new final or abstract instance method on an extensible type");
            }
        }
    }
}
