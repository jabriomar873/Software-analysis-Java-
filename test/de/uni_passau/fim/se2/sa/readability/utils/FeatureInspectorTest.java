package de.uni_passau.fim.se2.sa.readability.utils;

import de.uni_passau.fim.se2.sa.readability.features.*;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

class FeatureInspectorTest {
    @Test
    void inspectAllSnippets() throws Exception {
        List<FeatureMetric> metrics = List.of(
            new NumberLinesFeature(),
            new TokenEntropyFeature(),
            new HalsteadVolumeFeature(),
            new CyclomaticComplexityFeature()
        );
        java.util.Map<String, double[]> values = new java.util.TreeMap<>();
        for (Path p : Files.list(Path.of("resources/snippets")).sorted().toList()) {
            String code = Files.readString(p);
            double[] v = new double[metrics.size()];
            for (int i = 0; i < metrics.size(); i++) {
                v[i] = metrics.get(i).computeMetric(code);
            }
            values.put(p.getFileName().toString(), v);
        }

        // Print snippets with zero or very low cyclomatic complexity
        for (java.util.Map.Entry<String, double[]> e : values.entrySet()) {
            double[] v = e.getValue();
            if (v[3] == 0.0) {
                System.out.println(e.getKey() + ": CC=" + v[3] + " NL=" + v[0] + " TE=" + v[1] + " HV=" + v[2]);
            }
        }

        // Count total
        System.out.println("Total snippets: " + values.size());
    }
}
