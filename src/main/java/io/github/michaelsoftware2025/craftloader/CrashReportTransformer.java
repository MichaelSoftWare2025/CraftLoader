package io.github.michaelsoftware2025.craftloader;

import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.IllegalClassFormatException;
import java.security.ProtectionDomain;

import org.objectweb.asm.*;

public class CrashReportTransformer implements ClassFileTransformer {

    @Override
    public byte[] transform(ClassLoader loader,
                            String className,
                            Class<?> classBeingRedefined,
                            ProtectionDomain protectionDomain,
                            byte[] classfileBuffer) throws IllegalClassFormatException {

        if (className == null) return classfileBuffer;

        if (className.equals("net/minecraft/CrashReport")) {
            CraftLogger.info("Found CrashReport class");

            try {
                ClassReader classReader = new ClassReader(classfileBuffer);
                ClassWriter classWriter = new ClassWriter(classReader, ClassWriter.COMPUTE_MAXS | ClassWriter.COMPUTE_FRAMES);

                ClassVisitor classVisitor = new ClassVisitor(Opcodes.ASM9, classWriter) {
                    @Override
                    public MethodVisitor visitMethod(int access, String name, String descriptor,
                                                     String signature, String[] exceptions) {

                        MethodVisitor mv = super.visitMethod(access, name, descriptor, signature, exceptions);

                        // Перехватываем getFriendlyReport(ReportType, List)
                        if (name.equals("getFriendlyReport") &&
                                descriptor.equals("(Lnet/minecraft/ReportType;Ljava/util/List;)Ljava/lang/String;")) {

                            CraftLogger.info("Injecting into getFriendlyReport(ReportType, List)");

                            return new MethodVisitor(Opcodes.ASM9, mv) {
                                @Override
                                public void visitInsn(int opcode) {
                                    if (opcode == Opcodes.ARETURN) {
                                        CraftLogger.debug("getFriendlyReport is about to return. Capturing report...");
                                        // Дублируем готовую строку для нашего метода
                                        mv.visitInsn(Opcodes.DUP);
                                        // Вызываем статический метод CrashWindow.showReport
                                        mv.visitMethodInsn(Opcodes.INVOKESTATIC,
                                                "io/github/michaelsoftware2025/craftloader/CrashWindow",
                                                "showReport",
                                                "(Ljava/lang/String;)V",
                                                false);
                                    }
                                    mv.visitInsn(opcode);
                                }
                            };
                        }

                        // Перехватываем getFriendlyReport(ReportType)
                        if (name.equals("getFriendlyReport") &&
                                descriptor.equals("(Lnet/minecraft/ReportType;)Ljava/lang/String;")) {

                            CraftLogger.info("Injecting into getFriendlyReport(ReportType)");

                            return new MethodVisitor(Opcodes.ASM9, mv) {
                                @Override
                                public void visitInsn(int opcode) {
                                    if (opcode == Opcodes.ARETURN) {
                                        CraftLogger.debug("getFriendlyReport is about to return. Capturing report...");
                                        mv.visitInsn(Opcodes.DUP);
                                        mv.visitMethodInsn(Opcodes.INVOKESTATIC,
                                                "io/github/michaelsoftware2025/craftloader/CrashWindow",
                                                "showReport",
                                                "(Ljava/lang/String;)V",
                                                false);
                                    }
                                    mv.visitInsn(opcode);
                                }
                            };
                        }

                        return mv;
                    }
                };

                classReader.accept(classVisitor, 0);
                byte[] transformed = classWriter.toByteArray();
                CraftLogger.info("CrashReport transformation completed!");
                return transformed;

            } catch (Exception e) {
                CraftLogger.error("Failed to transform CrashReport: " + e.getMessage());
                e.printStackTrace();
                return classfileBuffer;
            }
        }

        return classfileBuffer;
    }
}