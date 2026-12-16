package org.example.report;

import org.example.model.Report;

public class ConsoleReportWriter {

    public void write(Report report) {
        var project = report.project();
        var abc = project.abc();

        System.out.printf("Max inheritance depth: %d%n", project.maxInheritanceDepth());
        System.out.printf("Average inheritance depth: %f%n", project.avgInheritanceDepth());
        System.out.printf("Average overridden methods: %f%n", project.avgOverriddenMethods());
        System.out.printf("Average field count: %f%n", project.avgFieldCount());
        System.out.printf("ABC: %f (A: %d, B: %d, C: %d)%n", abc.score(), abc.assignments, abc.branches,
                abc.conditions);

        System.out.println();
        System.out.println("Class metrics:");

        report.classes().forEach((name, metrics) -> {
            var classAbc = metrics.abc();

            System.out.printf("%n%s:%n", name);

            if (metrics.inheritanceDepth() != null) {
                System.out.printf("  Inheritance depth: %d%n", metrics.inheritanceDepth());
                System.out.printf("  Overridden methods: %d%n", metrics.overriddenMethods());
                System.out.printf("  Field count: %d%n", metrics.fieldCount());
            }

            System.out.printf(
                    "  ABC: %f (A: %d, B: %d, C: %d)%n",
                    classAbc.score(),
                    classAbc.assignments,
                    classAbc.branches,
                    classAbc.conditions
            );
        });
    }
}