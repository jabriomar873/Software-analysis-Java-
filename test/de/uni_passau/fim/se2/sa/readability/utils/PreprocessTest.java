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
import static org.junit.jupiter.api.Assertions.assertThrows;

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

    @Test
    void ignoresNonSnippetFilesAndDirectories() throws IOException {
        Path snippet2 = tempDir.resolve("2.jsnp");
        Path snippet1 = tempDir.resolve("1.jsnp");
        Files.writeString(snippet2, "void b(){}", StandardCharsets.UTF_8);
        Files.writeString(snippet1, "void a(){}", StandardCharsets.UTF_8);
        Files.writeString(tempDir.resolve("notes.txt"), "ignore", StandardCharsets.UTF_8);
        Files.createDirectories(tempDir.resolve("nested"));

        Path truth = tempDir.resolve("truth.csv");
        String truthCsv = String.join(System.lineSeparator(),
                "Rater,Snippet1,Snippet2",
                "R1,3.6,3.6"
        );
        Files.writeString(truth, truthCsv, StandardCharsets.UTF_8);

        FeatureMetric feature = new ConstantFeature("A", 1.0);
        List<FeatureMetric> metrics = List.of(feature);

        StringBuilder csv = new StringBuilder();
        Preprocess.collectCSVBody(tempDir, truth.toFile(), csv, metrics);

        String expected = String.join(System.lineSeparator(),
                "1.jsnp,1.00,Y",
                "2.jsnp,1.00,Y",
                ""
        );

        assertEquals(expected, csv.toString());
    }

    @Test
    void ordersSnippetsByNumericIndex() throws IOException {
        Files.writeString(tempDir.resolve("10.jsnp"), "void a(){}", StandardCharsets.UTF_8);
        Files.writeString(tempDir.resolve("2.jsnp"), "void b(){}", StandardCharsets.UTF_8);

        Path truth = tempDir.resolve("truth.csv");
        String truthCsv = String.join(System.lineSeparator(),
                "Rater,Snippet2,Snippet10",
                "R1,4,4"
        );
        Files.writeString(truth, truthCsv, StandardCharsets.UTF_8);

        FeatureMetric feature = new ConstantFeature("A", 1.0);
        List<FeatureMetric> metrics = List.of(feature);

        StringBuilder csv = new StringBuilder();
        Preprocess.collectCSVBody(tempDir, truth.toFile(), csv, metrics);

        String expected = String.join(System.lineSeparator(),
                "2.jsnp,1.00,Y",
                "10.jsnp,1.00,Y",
                ""
        );

        assertEquals(expected, csv.toString());
    }

    @Test
    void throwsWhenSnippetNameIsInvalid() throws IOException {
        Files.writeString(tempDir.resolve("alpha.jsnp"), "void a(){}", StandardCharsets.UTF_8);
        Files.writeString(tempDir.resolve("beta.jsnp"), "void b(){}", StandardCharsets.UTF_8);

        Path truth = tempDir.resolve("truth.csv");
        String truthCsv = String.join(System.lineSeparator(), "Rater,Snippet1", "R1,4");
        Files.writeString(truth, truthCsv, StandardCharsets.UTF_8);

        FeatureMetric feature = new ConstantFeature("A", 1.0);
        List<FeatureMetric> metrics = List.of(feature);

        StringBuilder csv = new StringBuilder();
        assertThrows(IOException.class, () -> Preprocess.collectCSVBody(tempDir, truth.toFile(), csv, metrics));
    }

    @Test
    void parsesTruthScoresWithEdgeCases() throws IOException {
        Files.writeString(tempDir.resolve("1.jsnp"), "void a(){}", StandardCharsets.UTF_8);
        Files.writeString(tempDir.resolve("2.jsnp"), "void b(){}", StandardCharsets.UTF_8);

        Path truth = tempDir.resolve("truth.csv");
        String truthCsv = String.join(System.lineSeparator(),
                "Rater,Snippet1,Snippet2,SnippetX",
                "R1,4,",
                "",
                "R2,3",
                "R3,notnum,2",
                "Mean,4,4",
                "R4,5,1"
        );
        Files.writeString(truth, truthCsv, StandardCharsets.UTF_8);

        FeatureMetric feature = new ConstantFeature("A", 2.0);
        List<FeatureMetric> metrics = List.of(feature);

        StringBuilder csv = new StringBuilder();
        Preprocess.collectCSVBody(tempDir, truth.toFile(), csv, metrics);

        String expected = String.join(System.lineSeparator(),
                "1.jsnp,2.00,Y",
                "2.jsnp,2.00,N",
                ""
        );

        assertEquals(expected, csv.toString());
    }

    @Test
    void throwsWhenTruthFileIsEmpty() throws IOException {
        Files.writeString(tempDir.resolve("1.jsnp"), "void a(){}", StandardCharsets.UTF_8);

        Path truth = tempDir.resolve("truth.csv");
        Files.writeString(truth, "", StandardCharsets.UTF_8);

        FeatureMetric feature = new ConstantFeature("A", 1.0);
        List<FeatureMetric> metrics = List.of(feature);

        StringBuilder csv = new StringBuilder();
        assertThrows(IOException.class, () -> Preprocess.collectCSVBody(tempDir, truth.toFile(), csv, metrics));
    }

    @Test
    void handlesRowWithFewerThanTwoParts() throws IOException {
        Files.writeString(tempDir.resolve("1.jsnp"), "void a(){}", StandardCharsets.UTF_8);

        Path truth = tempDir.resolve("truth.csv");
        String truthCsv = String.join(System.lineSeparator(),
                "Rater,Snippet1",
                "R1",
                "R2,4"
        );
        Files.writeString(truth, truthCsv, StandardCharsets.UTF_8);

        FeatureMetric feature = new ConstantFeature("A", 1.0);
        List<FeatureMetric> metrics = List.of(feature);

        StringBuilder csv = new StringBuilder();
        Preprocess.collectCSVBody(tempDir, truth.toFile(), csv, metrics);

        assertEquals("1.jsnp,1.00,Y" + System.lineSeparator(), csv.toString());
    }

    @Test
    void handlesEmptyValueInMiddleColumn() throws IOException {
        Files.writeString(tempDir.resolve("1.jsnp"), "void a(){}", StandardCharsets.UTF_8);
        Files.writeString(tempDir.resolve("2.jsnp"), "void b(){}", StandardCharsets.UTF_8);

        Path truth = tempDir.resolve("truth.csv");
        String truthCsv = String.join(System.lineSeparator(),
                "Rater,Snippet1,Snippet2",
                "R1,,4",
                "R2,3,5"
        );
        Files.writeString(truth, truthCsv, StandardCharsets.UTF_8);

        FeatureMetric feature = new ConstantFeature("A", 1.0);
        List<FeatureMetric> metrics = List.of(feature);

        StringBuilder csv = new StringBuilder();
        Preprocess.collectCSVBody(tempDir, truth.toFile(), csv, metrics);

        String expected = String.join(System.lineSeparator(),
                "1.jsnp,1.00,N",
                "2.jsnp,1.00,Y",
                ""
        );

        assertEquals(expected, csv.toString());
    }

    @Test
    void throwsWhenSnippetHasNoValidRatings() throws IOException {
        Files.writeString(tempDir.resolve("1.jsnp"), "void a(){}", StandardCharsets.UTF_8);
        Files.writeString(tempDir.resolve("2.jsnp"), "void b(){}", StandardCharsets.UTF_8);

        Path truth = tempDir.resolve("truth.csv");
        String truthCsv = String.join(System.lineSeparator(),
                "Rater,Snippet1,Snippet2",
                "R1,,4",
                "R2,,5"
        );
        Files.writeString(truth, truthCsv, StandardCharsets.UTF_8);

        FeatureMetric feature = new ConstantFeature("A", 1.0);
        List<FeatureMetric> metrics = List.of(feature);

        StringBuilder csv = new StringBuilder();
        assertThrows(IOException.class, () -> Preprocess.collectCSVBody(tempDir, truth.toFile(), csv, metrics));
    }

    @Test
    void handlesNonSnippetHeader() throws IOException {
        Files.writeString(tempDir.resolve("1.jsnp"), "void a(){}", StandardCharsets.UTF_8);

        Path truth = tempDir.resolve("truth.csv");
        String truthCsv = String.join(System.lineSeparator(),
                "Rater,Snippet1,Other",
                "R1,4,3"
        );
        Files.writeString(truth, truthCsv, StandardCharsets.UTF_8);

        FeatureMetric feature = new ConstantFeature("A", 1.0);
        List<FeatureMetric> metrics = List.of(feature);

        StringBuilder csv = new StringBuilder();
        Preprocess.collectCSVBody(tempDir, truth.toFile(), csv, metrics);

        assertEquals("1.jsnp,1.00,Y" + System.lineSeparator(), csv.toString());
    }

    @Test
    void extractSnippetIndexWithoutJsnpExtension() {
        assertEquals(Integer.MAX_VALUE, Preprocess.extractSnippetIndex("alpha.txt"));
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
