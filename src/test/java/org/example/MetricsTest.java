package org.example;

import java.io.IOException;

import org.example.model.ProjectMetrics;
import org.example.report.ReportGenerator;
import org.example.visitor.ClassInfoExtractor;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Type;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MetricsTest {
    static class Animal {
        String name;

        void speak() {
        }
    }

    static class Dog extends Animal {
        static int dogCount;
        int age;

        @Override
        void speak() {
        }

        void speak(int times) {
            for (int i = 0; i < times; i++) {
                speak();
            }
        }
    }

    static class Puppy extends Dog {
    }

    static class AnimalSounds {
        String sound(int id) {
            return switch (id) {
                case 1 -> "woof";
                case 2 -> "meow";
                case 3 -> "moo";
                default -> "unknown";
            };
        }
    }


    @Test
    void threeGenerationsHaveDepthsZeroOneAndTwo() throws IOException {
        var metrics = analyze(Animal.class, Dog.class, Puppy.class);

        assertEquals(2, metrics.maxInheritanceDepth());
        assertEquals(1.0, metrics.avgInheritanceDepth());
    }

    @Test
    void countsOverridesButNotOverloads() throws IOException {
        var metrics = analyze(Animal.class, Dog.class);

        assertEquals(0.5, metrics.avgOverriddenMethods());
    }

    @Test
    void countsStaticAndInstanceFieldsButNotInheritedFields() throws IOException {
        var metrics = analyze(Animal.class, Dog.class);

        assertEquals(1.5, metrics.avgFieldCount());
    }

    @Test
    void countsLoopInstructionsOnce() throws IOException {
        var abc = analyze(Dog.class).abc();

        assertEquals(1, abc.assignments); // int i = 0, без i++
        assertEquals(2, abc.branches);    // super() и speak()
        assertEquals(1, abc.conditions);  // i < times
        assertEquals(Math.sqrt(6), abc.score());
    }

    @Test
    void countsInterfaceImplementationButExcludesInterfaceFromAverage() throws IOException {
        interface Pet {
            void play();
        }

        class Cat implements Pet {
            @Override
            public void play() {
            }
        }

        var metrics = analyze(Pet.class, Cat.class);

        assertEquals(1.0, metrics.avgOverriddenMethods());
    }

    @Test
    void countsSwitchWithSeveralCasesAsOneCondition() throws IOException {
        var abc = analyze(AnimalSounds.class).abc();

        assertEquals(1, abc.conditions);
    }

    private ProjectMetrics analyze(Class<?>... classes) throws IOException {
        var extractor = new ClassInfoExtractor();
        for (var type : classes) {
            try (var bytes = type.getResourceAsStream("/" + Type.getInternalName(type) + ".class")) {
                new ClassReader(bytes).accept(extractor, 0);
            }
        }
        return new ReportGenerator().generate(extractor.getClassInfoByName()).project();
    }
}
