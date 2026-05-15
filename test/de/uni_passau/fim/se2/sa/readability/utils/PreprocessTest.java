package de.uni_passau.fim.se2.sa.readability.utils;

import de.uni_passau.fim.se2.sa.readability.features.FeatureMetric;
import de.uni_passau.fim.se2.sa.readability.features.NumberLinesFeature;
import de.uni_passau.fim.se2.sa.readability.features.TokenEntropyFeature;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PreprocessTest {

    @TempDir
    Path tempDir;

    @Test
    void testCsvContainsCorrectNumberOfRows() throws IOException {
        Path sourceDir = Files.createDirectory(tempDir.resolve("snippets"));
        Files.writeString(sourceDir.resolve("1.jsnp"), "int x = 10;");
        Files.writeString(sourceDir.resolve("2.jsnp"), "int y = 20;");
        File truthFile = createTruthFileWithMean(tempDir, 4.0, 3.0);
        StringBuilder csv = new StringBuilder();

        Preprocess.collectCSVBody(sourceDir, truthFile, csv, List.of(new NumberLinesFeature()));

        String result = csv.toString();
        String[] lines = result.split(System.lineSeparator());
        assertEquals(2, lines.length, "Should have 2 data rows");
    }

    @Test
    void testFeatureValuesRoundedToTwoDecimals() throws IOException {
        Path sourceDir = Files.createDirectory(tempDir.resolve("snippets"));
        Files.writeString(sourceDir.resolve("1.jsnp"), "int x = 10;\nint y = 20;");
        File truthFile = createTruthFile(tempDir);
        StringBuilder csv = new StringBuilder();

        Preprocess.collectCSVBody(sourceDir, truthFile, csv, List.of(new NumberLinesFeature()));

        String result = csv.toString();
        assertTrue(result.contains("1.jsnp,2.00,Y"), "Should contain correctly formatted row");
    }

    @Test
    void testTruthThresholdY() throws IOException {
        Path sourceDir = Files.createDirectory(tempDir.resolve("snippets"));
        Files.writeString(sourceDir.resolve("1.jsnp"), "int x = 10;");
        File truthFile = createTruthFileWithMean(tempDir, 4.0);
        StringBuilder csv = new StringBuilder();

        Preprocess.collectCSVBody(sourceDir, truthFile, csv, List.of(new NumberLinesFeature()));

        String result = csv.toString();
        assertTrue(result.contains(",Y"), "Mean 4.0 >= 3.6 should be Y");
    }

    @Test
    void testTruthThresholdN() throws IOException {
        Path sourceDir = Files.createDirectory(tempDir.resolve("snippets"));
        Files.writeString(sourceDir.resolve("1.jsnp"), "int x = 10;");
        File truthFile = createTruthFileWithMean(tempDir, 2.0);
        StringBuilder csv = new StringBuilder();

        Preprocess.collectCSVBody(sourceDir, truthFile, csv, List.of(new NumberLinesFeature()));

        String result = csv.toString();
        assertTrue(result.contains(",N"), "Mean 2.0 < 3.6 should be N");
    }

    @Test
    void testRowsInNumericOrder() throws IOException {
        Path sourceDir = Files.createDirectory(tempDir.resolve("snippets"));
        Files.writeString(sourceDir.resolve("10.jsnp"), "// file 10");
        Files.writeString(sourceDir.resolve("2.jsnp"), "// file 2");
        Files.writeString(sourceDir.resolve("1.jsnp"), "// file 1");
        File truthFile = createTruthFileWithMean(tempDir, 4.0, 4.0, 4.0, 4.0, 4.0, 4.0, 4.0, 4.0, 4.0, 4.0);
        StringBuilder csv = new StringBuilder();

        Preprocess.collectCSVBody(sourceDir, truthFile, csv, List.of(new NumberLinesFeature()));

        String result = csv.toString();
        String[] lines = result.split(System.lineSeparator());
        assertTrue(lines[0].startsWith("1.jsnp"), "First row should be 1.jsnp, was: " + lines[0]);
        assertTrue(lines[1].startsWith("2.jsnp"), "Second row should be 2.jsnp, was: " + lines[1]);
        assertTrue(lines[2].startsWith("10.jsnp"), "Third row should be 10.jsnp, was: " + lines[2]);
    }

    @Test
    void testMultipleFeatures() throws IOException {
        Path sourceDir = Files.createDirectory(tempDir.resolve("snippets"));
        Files.writeString(sourceDir.resolve("1.jsnp"), "int x = 10;");
        File truthFile = createTruthFile(tempDir);
        StringBuilder csv = new StringBuilder();
        List<FeatureMetric> metrics = Arrays.asList(
            new NumberLinesFeature(), new TokenEntropyFeature()
        );

        Preprocess.collectCSVBody(sourceDir, truthFile, csv, metrics);

        String result = csv.toString();
        assertTrue(result.startsWith("1.jsnp,"));
        String[] parts = result.split(",");
        assertEquals(4, parts.length, "Row should have 4 columns (File + 2 features + Truth)");
    }

    @Test
    void testNonJsnpFilesAreFiltered() throws IOException {
        Path sourceDir = Files.createDirectory(tempDir.resolve("snippets"));
        Files.writeString(sourceDir.resolve("1.jsnp"), "int x = 10;");
        Files.writeString(sourceDir.resolve("readme.txt"), "not a snippet");
        Files.writeString(sourceDir.resolve("notes.md"), "not a snippet");
        File truthFile = createTruthFileWithMean(tempDir, 4.0);
        StringBuilder csv = new StringBuilder();

        Preprocess.collectCSVBody(sourceDir, truthFile, csv, List.of(new NumberLinesFeature()));

        String result = csv.toString();
        String[] lines = result.split(System.lineSeparator());
        assertEquals(1, lines.length, "Only .jsnp files should be processed");
    }

    @Test
    void testTruthThresholdExactlyAtBoundary() throws IOException {
        Path sourceDir = Files.createDirectory(tempDir.resolve("snippets"));
        Files.writeString(sourceDir.resolve("1.jsnp"), "int x = 10;");
        File truthFile = createTruthFileWithMean(tempDir, 3.6);
        StringBuilder csv = new StringBuilder();

        Preprocess.collectCSVBody(sourceDir, truthFile, csv, List.of(new NumberLinesFeature()));

        String result = csv.toString();
        assertTrue(result.contains(",Y"), "Mean exactly 3.6 >= 3.6 should be Y");
    }

    @Test
    void testEmptyTruthFile() throws IOException {
        Path sourceDir = Files.createDirectory(tempDir.resolve("snippets"));
        Files.writeString(sourceDir.resolve("1.jsnp"), "int x = 10;");
        Path truthPath = tempDir.resolve("empty.csv");
        Files.writeString(truthPath, "");
        StringBuilder csv = new StringBuilder();

        Preprocess.collectCSVBody(sourceDir, truthPath.toFile(), csv, List.of(new NumberLinesFeature()));

        String result = csv.toString().trim();
        assertTrue(result.contains(",N"),
                "Empty truth file should default mean to 0.0 which is < 3.6, giving N");
    }

    @Test
    void testTruthFileWithoutMeanRow() throws IOException {
        Path sourceDir = Files.createDirectory(tempDir.resolve("snippetsNoMean"));
        Files.writeString(sourceDir.resolve("1.jsnp"), "int x = 10;");
        Path truthPath = tempDir.resolve("noMean.csv");
        Files.writeString(truthPath, "Rater,Snippet1" + System.lineSeparator());
        StringBuilder csv = new StringBuilder();

        Preprocess.collectCSVBody(sourceDir, truthPath.toFile(), csv, List.of(new NumberLinesFeature()));

        String result = csv.toString().trim();
        assertTrue(result.contains(",N"),
                "Missing Mean row should default to 0.0 -> N");
    }

    private File createTruthFile(Path tempDir) throws IOException {
        return createTruthFileWithMean(tempDir, 4.0);
    }

    private File createTruthFileWithMean(Path tempDir, double... means) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("Rater");
        for (int i = 1; i <= means.length; i++) {
            sb.append(",Snippet").append(i);
        }
        sb.append(System.lineSeparator());

        sb.append("Mean");
        for (double mean : means) {
            sb.append(",").append(mean);
        }
        sb.append(System.lineSeparator());

        Path truthPath = tempDir.resolve("truth.csv");
        Files.writeString(truthPath, sb.toString());
        return truthPath.toFile();
    }
}
