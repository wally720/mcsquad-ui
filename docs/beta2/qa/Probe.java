import java.lang.classfile.*;
import java.lang.classfile.instruction.ReturnInstruction;
import java.lang.constant.ClassDesc;
import java.lang.constant.MethodTypeDesc;
import java.lang.instrument.*;
import java.security.ProtectionDomain;
import java.util.jar.JarFile;
import static java.lang.constant.ConstantDescs.*;

public class Probe {
    public static void premain(String jar, Instrumentation inst) throws Exception {
        inst.appendToBootstrapClassLoaderSearch(new JarFile(jar));
        inst.addTransformer(new ClassFileTransformer() {
            public byte[] transform(ClassLoader loader, String name, Class<?> old,
                    ProtectionDomain domain, byte[] data) {
                String method = switch(name) {
                    case "com/mcsquad/ui/client/StudioScreen" -> "compose";
                    case "com/mojang/blaze3d/platform/Window" -> "updateFullscreenIfChanged";
                    case "com/mcsquad/ui/client/Hud" -> "draw";
                    case null, default -> null;
                };
                if (method == null) return null;
                ClassFile api=ClassFile.of();
                return api.transformClass(api.parse(data), ClassTransform.transformingMethods(
                    m -> m.methodName().equalsString(method), MethodTransform.transformingCode(
                    CodeTransform.ofStateful(() -> new CodeTransform() {
                        int start;
                        final ClassDesc sampler=ClassDesc.of("Sampler");
                        public void atStart(CodeBuilder b) {
                            if (method.equals("compose")) {
                                start=b.allocateLocal(TypeKind.LONG);
                                b.invokestatic(ClassDesc.of("java.lang.System"),"nanoTime",MethodTypeDesc.of(CD_long)).lstore(start);
                            } else b.invokestatic(sampler,method.equals("draw")?"beginHud":"frame",MethodTypeDesc.of(CD_void));
                        }
                        public void accept(CodeBuilder b,CodeElement e) {
                            if (e instanceof ReturnInstruction) {
                                if (method.equals("draw")) {
                                    for(String field:new String[]{"totalRaster","totalCopy","totalSubmit","totalBytes"})
                                        b.getstatic(ClassDesc.of("com.mcsquad.ui.client.Metrics"),field,CD_long);
                                    b.invokestatic(sampler,"endHud",MethodTypeDesc.of(CD_void,CD_long,CD_long,CD_long,CD_long));
                                } else if(method.equals("compose")) {
                                    b.invokestatic(ClassDesc.of("java.lang.System"),"nanoTime",MethodTypeDesc.of(CD_long)).lload(start).lsub()
                                        .invokestatic(sampler,"composed",MethodTypeDesc.of(CD_void,CD_long));
                                }
                            }
                            b.with(e);
                        }
                    }))));
            }
        });
    }
}
