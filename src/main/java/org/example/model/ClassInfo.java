package org.example.model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.objectweb.asm.Opcodes;

public final class ClassInfo {
    private final String name;
    private final String superName;
    private final int access;
    private final AbcMetrics abcMetrics;
    private final List<String> interfaces;
    private final List<MethodInfo> methods;
    private int fieldCount;
    private final Map<String, List<MethodInfo>> bridges = new HashMap<>();


    public ClassInfo(
            String name,
            String superName,
            int access,
            AbcMetrics abcMetrics,
            List<String> interfaces,
            List<MethodInfo> methods
    ) {
        this.name = name;
        this.superName = superName;
        this.access = access;
        this.abcMetrics = abcMetrics;
        this.interfaces = interfaces;
        this.methods = methods;
    }

    public String name() {
        return name;
    }

    public String superName() {
        return superName;
    }

    public int access() {
        return access;
    }

    public AbcMetrics abcMetrics() {
        return abcMetrics;
    }

    public List<String> interfaces() {
        return interfaces;
    }

    public List<MethodInfo> methods() {
        return methods;
    }

    public int fieldCount() {
        return fieldCount;
    }

    public void incrementFieldCount() {
        fieldCount++;
    }

    public boolean isInterface() {
        return (access & Opcodes.ACC_INTERFACE) != 0;
    }

    public String packageName() {
        int index = name.lastIndexOf('/');
        return index == -1 ? "" : name.substring(0, index);
    }

    public Map<String, List<MethodInfo>> bridges() {
        return bridges;
    }
}
