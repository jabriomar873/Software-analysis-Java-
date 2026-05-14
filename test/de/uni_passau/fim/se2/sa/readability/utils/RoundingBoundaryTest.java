package de.uni_passau.fim.se2.sa.readability.utils;

import de.uni_passau.fim.se2.sa.readability.features.*;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

class RoundingBoundaryTest {
    @Test
    void findBoundaryValues() throws Exception {
        List<FeatureMetric> metrics = List.of(
            new NumberLinesFeature(),
            new TokenEntropyFeature(),
            new HalsteadVolumeFeature(),
            new CyclomaticComplexityFeature()
        );
        for (Path p : Files.list(Path.of("resources/snippets")).sorted().toList()) {
            String code = Files.readString(p);
            for (int i = 0; i < metrics.size(); i++) {
                double raw = metrics.get(i).computeMetric(code);
                double frac = raw * 100 - Math.floor(raw * 100);
                if (frac >= 0.49 && frac <= 0.51) {
                    System.out.println(p.getFileName() + " " + metrics.get(i).getIdentifier() + "=" + raw + " frac=" + frac);
                }
            }
        }
    }
}
