package org.example;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.jar.JarFile;

import org.example.report.ConsoleReportWriter;
import org.example.report.JsonReportWriter;
import org.example.report.ReportGenerator;
import org.example.visitor.ClassInfoExtractor;
import org.objectweb.asm.ClassReader;

public class Main {
    private static boolean acceptable(String classFileName) {
        return classFileName.endsWith(".class")
                && !classFileName.contains("module-info.class")
                && !classFileName.contains("package-info.class");
    }

    public static void main(String[] args) throws IOException {
        if (args.length < 1 || args.length > 2) {
            System.err.println("Usage: java-bytecode <input.jar> [output.json]");
            System.exit(1);
        }

        var jarPath = Path.of(args[0]);
        var jsonPath = Path.of(args.length > 1 ? args[1] : "report.json");
        if (Files.exists(jsonPath) && Files.isSameFile(jarPath, jsonPath)) {
            System.err.println("Input and output files must be different");
            System.exit(1);
        }

        var infoExtractor = new ClassInfoExtractor();
        try (JarFile jar = new JarFile(jarPath.toString())) {
            var entries = jar.entries();
            while (entries.hasMoreElements()) {
                var entry = entries.nextElement();
                if (acceptable(entry.getName())) {
                    var reader = new ClassReader(jar.getInputStream(entry));
                    reader.accept(infoExtractor, 0);
                }
            }
        }

        var report = new ReportGenerator().generate(infoExtractor.getClassInfoByName());
        new ConsoleReportWriter().write(report);
        new JsonReportWriter().write(report, jsonPath);
    }
}
