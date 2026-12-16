package org.example.metrics;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.example.model.ClassInfo;
import org.example.model.MethodInfo;
import org.example.model.OverrideMetrics;
import org.objectweb.asm.Type;

import static org.objectweb.asm.Opcodes.ACC_PROTECTED;
import static org.objectweb.asm.Opcodes.ACC_PUBLIC;


public class OverrideMethodsCollector {
    private final Map<String, ClassInfo> classInfoByName;

    public OverrideMethodsCollector(Map<String, ClassInfo> classInfoByName) {
        this.classInfoByName = classInfoByName;
    }

    public OverrideMetrics collect() {
        int total = 0;
        Map<String, Integer> byClass = new HashMap<>();
        for (var info : classInfoByName.values()) {
            if (!info.isInterface()) {
                var current = countOverrides(info);
                total += current;
                byClass.put(info.name(), current);
            }
        }
        return new OverrideMetrics(byClass, byClass.isEmpty() ? 0 : (double) total / byClass.size());
    }

    private int countOverrides(ClassInfo classInfo) {
        int count = 0;
        for (var methodInfo : classInfo.methods()) {
            if (!methodInfo.isOverridable()) {
                continue;
            }

            if (isOverride(classInfo, methodInfo, classInfo, new HashSet<>())) {
                count++;
                continue;
            }

            var bridges = classInfo.bridges().get(methodInfo.name() + methodInfo.descriptor());
            if (bridges == null) {
                continue;
            }

            for (var bridge : bridges) {
                if (isOverride(classInfo, bridge, classInfo, new HashSet<>())) {
                    count++;
                    break;
                }
            }
        }
        return count;
    }

    private boolean isOverride(ClassInfo classInfo, MethodInfo methodInfo, ClassInfo rootClass,
                               Set<String> visited) {
        if (!visited.add(classInfo.name())) {
            return false;
        }

        if (classInfo != rootClass && findOverrideMethod(classInfo, rootClass, methodInfo)) {
            return true;
        }

        // check superclass
        var parent = classInfoByName.get(classInfo.superName());
        if (parent != null && isOverride(parent, methodInfo, rootClass, visited)) {
            return true;
        }

        // check interfaces
        for (var interfaceName : classInfo.interfaces()) {
            var interfaceInfo = classInfoByName.get(interfaceName);
            if (interfaceInfo != null && isOverride(interfaceInfo, methodInfo, rootClass, visited)) {
                return true;
            }
        }

        return false;
    }

    private static boolean findOverrideMethod(ClassInfo parentClass, ClassInfo childClass, MethodInfo childMethod) {
        for (var parentMethod : parentClass.methods()) {
            if (overrides(parentClass, parentMethod, childClass, childMethod)) {
                return true;
            }
        }
        return false;
    }

    private static boolean overrides(ClassInfo parentClass, MethodInfo parentMethod, ClassInfo childClass,
                                     MethodInfo childMethod) {
        if (!parentMethod.isOverridable()) {
            return false;
        }
        if (!childMethod.name().equals(parentMethod.name())) {
            return false;
        }
        if (!Arrays.equals(Type.getArgumentTypes(childMethod.descriptor()),
                Type.getArgumentTypes(parentMethod.descriptor()))) {
            return false;
        }

        if ((parentMethod.access() & (ACC_PUBLIC | ACC_PROTECTED)) == 0) {
            // package-private
            return childClass.packageName().equals(parentClass.packageName());
        }

        return true;
    }
}
