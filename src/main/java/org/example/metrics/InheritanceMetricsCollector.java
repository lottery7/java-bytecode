package org.example.metrics;

import java.util.HashMap;
import java.util.Map;

import org.example.model.ClassInfo;
import org.example.model.InheritanceMetrics;

public class InheritanceMetricsCollector {
    private final Map<String, ClassInfo> classInfoByName;

    public InheritanceMetricsCollector(Map<String, ClassInfo> classInfoByName) {
        this.classInfoByName = classInfoByName;
    }

    public InheritanceMetrics collect() {
        var depths = getDepths();
        var stat = depths.values().stream().mapToInt(d -> d).summaryStatistics();
        return new InheritanceMetrics(stat.getMax(), stat.getAverage(), depths);
    }

    private Map<String, Integer> getDepths() {
        Map<String, Integer> depths = new HashMap<>();
        for (var name : classInfoByName.keySet()) {
            getDepth(depths, name);
        }
        return depths;
    }

    private int getDepth(
            Map<String, Integer> depths,
            String current
    ) {
        if (depths.containsKey(current)) {
            return depths.get(current);
        }

        var info = classInfoByName.get(current);
        if (info.isInterface()) {
            return 0;
        }
        if (!classInfoByName.containsKey(info.superName())) {
            depths.put(current, 0);
            return 0;
        }

        int depth = 1 + getDepth(depths, info.superName());
        depths.put(current, depth);
        return depth;
    }
}
