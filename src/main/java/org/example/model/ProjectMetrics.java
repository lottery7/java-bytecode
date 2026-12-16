package org.example.model;

public record ProjectMetrics(
        int maxInheritanceDepth,
        double avgInheritanceDepth,
        double avgOverriddenMethods,
        double avgFieldCount,
        AbcMetrics abc
) {
}
