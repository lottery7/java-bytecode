package org.example.model;

import java.util.Map;

public record Report(
        ProjectMetrics project,
        Map<String, ClassMetrics> classes
) {
}
