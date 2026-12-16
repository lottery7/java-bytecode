package org.example.visitor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.example.model.AbcMetrics;
import org.example.model.ClassInfo;
import org.example.model.MethodInfo;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;

import static org.objectweb.asm.Opcodes.ACC_BRIDGE;
import static org.objectweb.asm.Opcodes.ACC_PRIVATE;
import static org.objectweb.asm.Opcodes.ACC_STATIC;
import static org.objectweb.asm.Opcodes.ASM9;
import static org.objectweb.asm.Opcodes.ASTORE;
import static org.objectweb.asm.Opcodes.DSTORE;
import static org.objectweb.asm.Opcodes.FSTORE;
import static org.objectweb.asm.Opcodes.IFEQ;
import static org.objectweb.asm.Opcodes.IFGE;
import static org.objectweb.asm.Opcodes.IFGT;
import static org.objectweb.asm.Opcodes.IFLE;
import static org.objectweb.asm.Opcodes.IFLT;
import static org.objectweb.asm.Opcodes.IFNE;
import static org.objectweb.asm.Opcodes.IFNONNULL;
import static org.objectweb.asm.Opcodes.IFNULL;
import static org.objectweb.asm.Opcodes.IF_ACMPEQ;
import static org.objectweb.asm.Opcodes.IF_ACMPNE;
import static org.objectweb.asm.Opcodes.IF_ICMPEQ;
import static org.objectweb.asm.Opcodes.IF_ICMPGE;
import static org.objectweb.asm.Opcodes.IF_ICMPGT;
import static org.objectweb.asm.Opcodes.IF_ICMPLE;
import static org.objectweb.asm.Opcodes.IF_ICMPLT;
import static org.objectweb.asm.Opcodes.IF_ICMPNE;
import static org.objectweb.asm.Opcodes.ISTORE;
import static org.objectweb.asm.Opcodes.LOOKUPSWITCH;
import static org.objectweb.asm.Opcodes.LSTORE;
import static org.objectweb.asm.Opcodes.TABLESWITCH;

public class ClassInfoExtractor extends ClassVisitor {
    private final Map<String, ClassInfo> classInfoByName = new HashMap<>();
    private ClassInfo currentClassInfo;

    public ClassInfoExtractor() {
        super(ASM9);
    }

    public Map<String, ClassInfo> getClassInfoByName() {
        return classInfoByName;
    }

    @Override
    public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
        var info = new ClassInfo(
                name,
                superName,
                access,
                new AbcMetrics(),
                List.of(interfaces),
                new ArrayList<>()
        );
        classInfoByName.put(name, info);
        currentClassInfo = info;
    }

    @Override
    public FieldVisitor visitField(int access, String name, String descriptor, String signature, Object value) {
        currentClassInfo.incrementFieldCount();
        return null;
    }

    @Override
    public MethodVisitor visitMethod(int access, String name, String descriptor, String signature,
                                     String[] exceptions) {
        var info = new MethodInfo(name, descriptor, access);
        currentClassInfo.methods().add(info);
        return new AbcMethodVisitor(currentClassInfo, info);
    }

    private static class AbcMethodVisitor extends MethodVisitor {
        private static final Set<Integer> ASSIGNMENT_OPCODES = Set.of(
                ISTORE, LSTORE, FSTORE, DSTORE, ASTORE
        );

        private static final Set<Integer> CONDITION_OPCODES = Set.of(
                IFEQ, IFNE, IFLT, IFGE, IFGT, IFLE,
                IF_ICMPEQ, IF_ICMPNE, IF_ICMPLT,
                IF_ICMPGE, IF_ICMPGT, IF_ICMPLE,
                IF_ACMPEQ, IF_ACMPNE,
                IFNULL, IFNONNULL,
                TABLESWITCH, LOOKUPSWITCH
        );

        private final ClassInfo classInfo;
        private final MethodInfo methodInfo;


        public AbcMethodVisitor(ClassInfo classInfo, MethodInfo methodInfo) {
            super(ASM9);
            this.classInfo = classInfo;
            this.methodInfo = methodInfo;
        }

        @Override
        public void visitVarInsn(int opcode, int varIndex) {
            if (ASSIGNMENT_OPCODES.contains(opcode)) {
                classInfo.abcMetrics().assignments++;
            }
        }

        @Override
        public void visitMethodInsn(int opcode, String owner, String name, String descriptor, boolean isInterface) {
            classInfo.abcMetrics().branches++;

            if ((methodInfo.access() & ACC_BRIDGE) != 0
                    && (methodInfo.access() & (ACC_PRIVATE | ACC_STATIC)) == 0
                    && owner.equals(classInfo.name())
                    && name.equals(methodInfo.name())
                    && !descriptor.equals(methodInfo.descriptor())) {
                classInfo.bridges()
                        .computeIfAbsent(name + descriptor, key -> new ArrayList<>())
                        .add(methodInfo);
            }
        }

        @Override
        public void visitInvokeDynamicInsn(String name, String descriptor, Handle bootstrapMethodHandle,
                                           Object... bootstrapMethodArguments) {
            classInfo.abcMetrics().branches++;
        }

        @Override
        public void visitJumpInsn(int opcode, Label label) {
            if (CONDITION_OPCODES.contains(opcode)) {
                classInfo.abcMetrics().conditions++;
            }
        }

        @Override
        public void visitTableSwitchInsn(int min, int max, Label dflt, Label... labels) {
            classInfo.abcMetrics().conditions++;
        }

        @Override
        public void visitLookupSwitchInsn(Label dflt, int[] keys, Label[] labels) {
            classInfo.abcMetrics().conditions++;
        }
    }
}
