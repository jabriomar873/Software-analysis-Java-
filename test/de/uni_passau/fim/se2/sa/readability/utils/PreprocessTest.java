package de.uni_passau.fim.se2.sa.readability.utils;

import de.uni_passau.fim.se2.sa.readability.features.FeatureMetric;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

// LLM-assisted test implementation.
class PreprocessTest {

    @TempDir
    Path tempDir;

    @Test
    void collectsCsvBodyInFilenameOrder() throws IOException {
        Path snippet2 = tempDir.resolve("2.jsnp");
        Path snippet1 = tempDir.resolve("1.jsnp");
        Files.writeString(snippet2, "void b(){}", StandardCharsets.UTF_8);
        Files.writeString(snippet1, "void a(){}", StandardCharsets.UTF_8);

        Path truth = tempDir.resolve("truth.csv");
        String truthCsv = String.join(System.lineSeparator(),
                "Rater,Snippet1,Snippet2",
                "R1,4,3",
                "R2,4,3",
                "Mean,4,3"
        );
        Files.writeString(truth, truthCsv, StandardCharsets.UTF_8);

        FeatureMetric featureA = new ConstantFeature("A", 1.234);
        FeatureMetric featureB = new ConstantFeature("B", 4.567);
        List<FeatureMetric> metrics = List.of(featureA, featureB);

        StringBuilder csv = new StringBuilder();
        Preprocess.collectCSVBody(tempDir, truth.toFile(), csv, metrics);

        String expected = String.join(System.lineSeparator(),
                "1.jsnp,1.23,4.57,Y",
                "2.jsnp,1.23,4.57,N",
                ""
        );

        assertEquals(expected, csv.toString());
    }

    private static final class ConstantFeature extends FeatureMetric {
        private final String id;
        private final double value;

        private ConstantFeature(String id, double value) {
            this.id = id;
            this.value = value;
        }

        @Override
        public double computeMetric(String codeSnippet) {
            return value;
        }

        @Override
        public String getIdentifier() {
            return id;
        }
    }
}
