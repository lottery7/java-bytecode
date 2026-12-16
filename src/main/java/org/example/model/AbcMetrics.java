package org.example.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class AbcMetrics {
    public int assignments;
    public int branches;
    public int conditions;

    public AbcMetrics() {
    }

    public void add(AbcMetrics other) {
        assignments += other.assignments;
        branches += other.branches;
        conditions += other.conditions;
    }

    @JsonProperty("score")
    public double score() {
        return Math.sqrt(
                (double) assignments * assignments
                        + (double) branches * branches
                        + (double) conditions * conditions
        );
    }
}
