package org.example.report;

import java.util.IntSummaryStatistics;
import java.util.Map;
import java.util.TreeMap;

import org.example.metrics.InheritanceMetricsCollector;
import org.example.metrics.OverrideMethodsCollector;
import org.example.model.AbcMetrics;
import org.example.model.ClassInfo;
import org.example.model.ClassMetrics;
import org.example.model.ProjectMetrics;
import org.example.model.Report;

public class ReportGenerator {

    public Report generate(Map<String, ClassInfo> classes) {
        var inheritance = new InheritanceMetricsCollector(classes).collect();
        var overrides = new OverrideMethodsCollector(classes).collect();

        var projectAbc = new AbcMetrics();
        var fieldStats = new IntSummaryStatistics();
        Map<String, ClassMetrics> classMetrics = new TreeMap<>();

        for (var info : classes.values()) {
            var name = info.name();

            if (!info.isInterface()) {
                projectAbc.add(info.abcMetrics());
                fieldStats.accept(info.fieldCount());
            }

            classMetrics.put(name, new ClassMetrics(
                    inheritance.depths().get(name),
                    overrides.overridesByClass().get(name),
                    info.isInterface() ? null : info.fieldCount(),
                    info.abcMetrics()
            ));
        }

        var projectMetrics = new ProjectMetrics(
                inheritance.maxDepth(),
                inheritance.avgDepth(),
                overrides.avgOverrides(),
                fieldStats.getAverage(),
                projectAbc
        );

        return new Report(projectMetrics, classMetrics);
    }
}