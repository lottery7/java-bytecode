package org.example.model;

import java.util.Map;

public record InheritanceMetrics(
        int maxDepth,
        double avgDepth,
        Map<String, Integer> depths
) {
}
