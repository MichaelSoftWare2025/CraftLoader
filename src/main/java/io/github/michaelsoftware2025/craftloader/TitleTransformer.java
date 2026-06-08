package io.github.michaelsoftware2025.craftloader;

import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.IllegalClassFormatException;
import java.security.ProtectionDomain;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

public class TitleTransformer implements ClassFileTransformer {

    @Override
    public byte[] transform(ClassLoader loader,
                            String className,
                            Class<?> classBeingRedefined,
                            ProtectionDomain protectionDomain,
                            byte[] classfileBuffer) throws IllegalClassFormatException {

        if (className == null) {
            return classfileBuffer;
        }

        if (className.equals("net/minecraft/client/Minecraft") ||
                className.equals("net/minecraft/client/MinecraftClient")) {

            CraftLogger.info("Found Minecraft class: " + className);
            CraftLogger.info("Starting transformation...");

            try {
                ClassReader classReader = new ClassReader(classfileBuffer);
                ClassWriter classWriter = new ClassWriter(classReader, ClassWriter.COMPUTE_MAXS | ClassWriter.COMPUTE_FRAMES);

                ClassVisitor classVisitor = new ClassVisitor(Opcodes.ASM9, classWriter) {

                    @Override
                    public MethodVisitor visitMethod(int access,
                                                     String name,
                                                     String descriptor,
                                                     String signature,
                                                     String[] exceptions) {

                        MethodVisitor mv = super.visitMethod(access, name, descriptor, signature, exceptions);

                        if (descriptor.equals("()Ljava/lang/String;")) {
                            if (name.equals("getWindowTitle") ||
                                    name.equals("getTitle") ||
                                    name.equals("createTitle") ||
                                    name.equals("getWindowTitleString")) {

                                return new MethodVisitor(Opcodes.ASM9, mv) {
                                    @Override
                                    public void visitCode() {
                                        mv.visitLdcInsn("CraftLoader - Minecraft");
                                        mv.visitInsn(Opcodes.ARETURN);
                                    }
                                };
                            }
                        }

                        return mv;
                    }
                };

                classReader.accept(classVisitor, 0);
                byte[] transformedClass = classWriter.toByteArray();
                CraftLogger.info("TitleTransformation completed successfully!");
                return transformedClass;

            } catch (Exception e) {
                CraftLogger.error("Error while transforming: " + e.getMessage());
                e.printStackTrace();
                return classfileBuffer;
            }
        }

        return classfileBuffer;
    }
}