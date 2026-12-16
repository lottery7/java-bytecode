package org.example.model;

public record ClassMetrics(
        Integer inheritanceDepth,
        Integer overriddenMethods,
        Integer fieldCount,
        AbcMetrics abc
) {
}
