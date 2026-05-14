package de.uni_passau.fim.se2.sa.readability.utils;

import de.uni_passau.fim.se2.sa.readability.features.FeatureMetric;
import de.uni_passau.fim.se2.sa.readability.features.NumberLinesFeature;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PreprocessTest {

    @TempDir
    Path tempDir;

    @Test
    void testCollectCSVBody() throws IOException {
        Path snippetsDir = tempDir.resolve("snippets");
        Files.createDirectories(snippetsDir);
        Files.writeString(snippetsDir.resolve("2.jsnp"), "line1\nline2");
        Files.writeString(snippetsDir.resolve("10.jsnp"), "line1\nline2\nline3");
        Files.writeString(snippetsDir.resolve("1.jsnp"), "line1");

        Path truthFile = tempDir.resolve("truth_scores.csv");
        Files.writeString(truthFile, "Rater,Snippet1,Snippet2,Snippet3,Snippet10\n" +
                "Evaluator1,4,5,2,5\n" +
                "Mean,3.6,4.0,2.0,4.5\n");

        StringBuilder csv = new StringBuilder();
        csv.append("File,NumberLines,Truth\n");
        List<FeatureMetric> features = List.of(new NumberLinesFeature());
        Preprocess.collectCSVBody(snippetsDir, truthFile.toFile(), csv, features);

        String result = csv.toString();
        String[] lines = result.split("\n");
        assertEquals(4, lines.length); // header + 3 data rows
        assertEquals("File,NumberLines,Truth", lines[0]);
        assertEquals("1.jsnp,1.00,Y", lines[1]);
        assertEquals("2.jsnp,2.00,Y", lines[2]);
        assertEquals("10.jsnp,3.00,Y", lines[3]);
    }

    @Test
    void testNumericFileOrder() throws IOException {
        Path snippetsDir = tempDir.resolve("snippets2");
        Files.createDirectories(snippetsDir);
        Files.writeString(snippetsDir.resolve("10.jsnp"), "a");
        Files.writeString(snippetsDir.resolve("2.jsnp"), "a\nb");

        Path truthFile = tempDir.resolve("truth_scores2.csv");
        Files.writeString(truthFile, "Rater,Snippet1,Snippet2\nMean,3.0,4.0\n");

        StringBuilder csv = new StringBuilder();
        csv.append("File,NumberLines,Truth\n");
        List<FeatureMetric> features = List.of(new NumberLinesFeature());
        Preprocess.collectCSVBody(snippetsDir, truthFile.toFile(), csv, features);

        String[] lines = csv.toString().split("\n");
        assertTrue(lines[1].startsWith("2.jsnp"));
        assertTrue(lines[2].startsWith("10.jsnp"));
    }

    @Test
    void testTruthThresholdBoundary() throws IOException {
        Path snippetsDir = tempDir.resolve("snippets3");
        Files.createDirectories(snippetsDir);
        Files.writeString(snippetsDir.resolve("1.jsnp"), "a");

        Path truthFile = tempDir.resolve("truth_scores3.csv");
        Files.writeString(truthFile, "Rater,Snippet1\nMean,3.6\n");

        StringBuilder csv = new StringBuilder();
        csv.append("File,NumberLines,Truth\n");
        List<FeatureMetric> features = List.of(new NumberLinesFeature());
        Preprocess.collectCSVBody(snippetsDir, truthFile.toFile(), csv, features);

        String[] lines = csv.toString().split("\n");
        assertEquals("1.jsnp,1.00,Y", lines[1]);
    }

    @Test
    void testDynamicHeader() throws IOException {
        Path snippetsDir = tempDir.resolve("snippets4");
        Files.createDirectories(snippetsDir);
        Files.writeString(snippetsDir.resolve("1.jsnp"), "a");

        Path truthFile = tempDir.resolve("truth_scores4.csv");
        Files.writeString(truthFile, "Rater,Snippet1\nMean,3.0\n");

        StringBuilder csv = new StringBuilder();
        csv.append("File,NumberLines\n");
        List<FeatureMetric> features = List.of(new NumberLinesFeature());
        Preprocess.collectCSVBody(snippetsDir, truthFile.toFile(), csv, features);

        assertTrue(csv.toString().contains("1.jsnp,1.00,N"));
    }

    @Test
    void testComputedMeanWhenNoMeanRow() throws IOException {
        Path snippetsDir = tempDir.resolve("snippets5");
        Files.createDirectories(snippetsDir);
        Files.writeString(snippetsDir.resolve("1.jsnp"), "a");

        Path truthFile = tempDir.resolve("truth_scores5.csv");
        Files.writeString(truthFile, "Rater,Snippet1\nEvaluator1,4\nEvaluator2,4\n");

        StringBuilder csv = new StringBuilder();
        csv.append("File,NumberLines,Truth\n");
        List<FeatureMetric> features = List.of(new NumberLinesFeature());
        Preprocess.collectCSVBody(snippetsDir, truthFile.toFile(), csv, features);

        String[] lines = csv.toString().split("\n");
        assertEquals("1.jsnp,1.00,Y", lines[1]);
    }

    @Test
    void testNonJsnpFileIgnored() throws IOException {
        Path snippetsDir = tempDir.resolve("snippets6");
        Files.createDirectories(snippetsDir);
        Files.writeString(snippetsDir.resolve("1.jsnp"), "a");
        Files.writeString(snippetsDir.resolve("readme.txt"), "not a snippet");

        Path truthFile = tempDir.resolve("truth_scores6.csv");
        Files.writeString(truthFile, "Rater,Snippet1\nMean,3.0\n");

        StringBuilder csv = new StringBuilder();
        csv.append("File,NumberLines,Truth\n");
        List<FeatureMetric> features = List.of(new NumberLinesFeature());
        Preprocess.collectCSVBody(snippetsDir, truthFile.toFile(), csv, features);

        String[] lines = csv.toString().split("\n");
        assertEquals(2, lines.length);
        assertEquals("1.jsnp,1.00,N", lines[1]);
    }

    @Test
    void testEmptyTruthFile() throws IOException {
        Path snippetsDir = tempDir.resolve("snippets7");
        Files.createDirectories(snippetsDir);
        Files.writeString(snippetsDir.resolve("1.jsnp"), "a");

        Path truthFile = tempDir.resolve("truth_scores7.csv");
        Files.writeString(truthFile, "");

        StringBuilder csv = new StringBuilder();
        csv.append("File,NumberLines,Truth\n");
        List<FeatureMetric> features = List.of(new NumberLinesFeature());
        Preprocess.collectCSVBody(snippetsDir, truthFile.toFile(), csv, features);

        String[] lines = csv.toString().split("\n");
        assertEquals("1.jsnp,1.00,N", lines[1]);
    }

    @Test
    void testExactMeanValue() throws IOException {
        Path snippetsDir = tempDir.resolve("snippets8");
        Files.createDirectories(snippetsDir);
        Files.writeString(snippetsDir.resolve("1.jsnp"), "a");

        Path truthFile = tempDir.resolve("truth_scores8.csv");
        Files.writeString(truthFile, "Rater,Snippet1\nEvaluator1,5\nEvaluator2,3\n");

        StringBuilder csv = new StringBuilder();
        csv.append("File,NumberLines,Truth\n");
        List<FeatureMetric> features = List.of(new NumberLinesFeature());
        Preprocess.collectCSVBody(snippetsDir, truthFile.toFile(), csv, features);

        String[] lines = csv.toString().split("\n");
        double mean = (5.0 + 3.0) / 2.0;
        String expectedTruth = mean >= 3.6 ? "Y" : "N";
        assertEquals("1.jsnp,1.00," + expectedTruth, lines[1]);
    }
}
