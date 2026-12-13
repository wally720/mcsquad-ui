import java.lang.classfile.*;
import java.lang.classfile.instruction.ReturnInstruction;
import java.lang.constant.ClassDesc;
import java.lang.constant.MethodTypeDesc;
import java.lang.instrument.*;
import java.security.ProtectionDomain;
import java.util.Set;

import static java.lang.constant.ConstantDescs.*;

/** External QA only. Print inclusive CPU-side wall time, never device time. */
public class Probe {
    public static void premain(String ignored, Instrumentation inst) {
        inst.addTransformer(new ClassFileTransformer() {
            public byte[] transform(ClassLoader loader, String name, Class<?> old,
                    ProtectionDomain domain, byte[] data) {
                if (name == null || !Set.of("com/mcsquad/ui/client/StudioScreen",
                        "com/mojang/blaze3d/platform/Window","com/mcsquad/ui/client/Hud","com/mcsquad/ui/client/Particles").contains(name)) return null;
                ClassFile api = ClassFile.of();
                for (String method : new String[]{"compose","updateFullscreenIfChanged","draw"}) {
                    data = api.transformClass(api.parse(data), ClassTransform.transformingMethods(
                            m -> m.methodName().equalsString(method), MethodTransform.transformingCode(
                            CodeTransform.ofStateful(() -> new CodeTransform() {
                    int start;
                    final ClassDesc print = ClassDesc.of("java.io.PrintStream");
                    public void atStart(CodeBuilder b) {
                        if (method.equals("updateFullscreenIfChanged")) {
                            var runtime = ClassDesc.of("java.lang.Runtime");
                            var system = ClassDesc.of("java.lang.System");
                            b.getstatic(system,"out",print).ldc("QA_runTick ")
                                .invokevirtual(print,"print",MethodTypeDesc.of(CD_void,CD_String))
                                .getstatic(system,"out",print)
                                .invokestatic(system,"nanoTime",MethodTypeDesc.of(CD_long))
                                .invokevirtual(print,"println",MethodTypeDesc.of(CD_void,CD_long))
                                .getstatic(system,"out",print).ldc("QA_heap ")
                                .invokevirtual(print,"print",MethodTypeDesc.of(CD_void,CD_String))
                                .getstatic(system,"out",print)
                                .invokestatic(runtime,"getRuntime",MethodTypeDesc.of(runtime))
                                .invokevirtual(runtime,"totalMemory",MethodTypeDesc.of(CD_long))
                                .invokestatic(runtime,"getRuntime",MethodTypeDesc.of(runtime))
                                .invokevirtual(runtime,"freeMemory",MethodTypeDesc.of(CD_long))
                                .lsub().invokevirtual(print,"println",MethodTypeDesc.of(CD_void,CD_long));
                            return;
                        }
                        start = b.allocateLocal(TypeKind.LONG);
                        b.invokestatic(ClassDesc.of("java.lang.System"),"nanoTime",MethodTypeDesc.of(CD_long)).lstore(start);
                    }
                    public void accept(CodeBuilder b, CodeElement e) {
                        if (!method.equals("updateFullscreenIfChanged") && e instanceof ReturnInstruction) {
                            int elapsed = b.allocateLocal(TypeKind.LONG);
                            b.invokestatic(ClassDesc.of("java.lang.System"),"nanoTime",MethodTypeDesc.of(CD_long))
                                    .lload(start).lsub().lstore(elapsed);
                            b.getstatic(ClassDesc.of("java.lang.System"),"out",print)
                                    .ldc("QA_" + method + " ")
                                    .invokevirtual(print,"print",MethodTypeDesc.of(CD_void,CD_String))
                                    .getstatic(ClassDesc.of("java.lang.System"),"out",print).lload(elapsed)
                                    .invokevirtual(print,"println",MethodTypeDesc.of(CD_void,CD_long));
                        }
                        b.with(e);
                    }
                }))));
                }
                return data;
            }
        });
    }
}
