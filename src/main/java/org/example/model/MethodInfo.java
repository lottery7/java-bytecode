package org.example.model;


import static org.objectweb.asm.Opcodes.ACC_BRIDGE;
import static org.objectweb.asm.Opcodes.ACC_PRIVATE;
import static org.objectweb.asm.Opcodes.ACC_STATIC;
import static org.objectweb.asm.Opcodes.ACC_SYNTHETIC;

public record MethodInfo(
        String name,
        String descriptor,
        int access
) {
    public boolean isOverridable() {
        return !name.equals("<init>") && !name.equals("<clinit>")
                && (access & (ACC_PRIVATE | ACC_STATIC | ACC_SYNTHETIC | ACC_BRIDGE)) == 0;
    }
}
