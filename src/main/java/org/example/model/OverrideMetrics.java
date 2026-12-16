package org.example.model;

import java.util.Map;

public record OverrideMetrics(
        Map<String, Integer> overridesByClass,
        double avgOverrides
) {
}
