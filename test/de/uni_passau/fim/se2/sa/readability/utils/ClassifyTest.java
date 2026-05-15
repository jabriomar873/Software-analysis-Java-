package de.uni_passau.fim.se2.sa.readability.utils;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import weka.classifiers.Evaluation;
import weka.core.Instances;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ClassifyTest {

    private final Path testDir;

    ClassifyTest() throws IOException {
        testDir = Files.createTempDirectory("classifyTest");
    }

    @AfterEach
    void cleanup() {
    }

    @Test
    void testLoadDatasetRemovesFileAttribute() throws IOException {
        File csvFile = createTestCsv(testDir, "test1.csv");
        Instances instances = Classify.loadDataset(csvFile);

        assertEquals(2, instances.numAttributes(),
                "Should have 2 attributes (Feature + Truth) after removing File");
        assertEquals("Feature1", instances.attribute(0).name());
        assertEquals("Truth", instances.attribute(1).name());
        assertEquals(1, instances.classIndex());
    }

    @Test
    void testLoadDatasetWithoutFileColumn() throws IOException {
        File csvFile = createCsvWithoutFileColumn(testDir, "nofile.csv");
        Instances instances = Classify.loadDataset(csvFile);

        assertEquals(3, instances.numAttributes(),
                "Should have 3 attributes when no File column present");
        assertEquals(2, instances.classIndex());
    }

    @Test
    void testTrainAndEvaluateProducesResults() throws Exception {
        File csvFile = createLargeTestCsv(testDir, "large.csv");
        Instances instances = Classify.loadDataset(csvFile);
        Evaluation eval = Classify.trainAndEvaluate(instances);

        assertNotNull(eval);
        assertTrue(eval.pctCorrect() >= 0.0);
        assertTrue(eval.pctCorrect() <= 100.0);
    }

    @Test
    void testTrainAndEvaluateWithBalancedData() throws Exception {
        File csvFile = createBalancedCsv(testDir, "balanced.csv");
        Instances instances = Classify.loadDataset(csvFile);
        Evaluation eval = Classify.trainAndEvaluate(instances);

        assertNotNull(eval);
        assertTrue(eval.areaUnderROC(0) >= 0.0);
    }

    private File createTestCsv(Path dir, String name) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("File,Feature1,Truth").append(System.lineSeparator());
        sb.append("1.jsnp,1.23,Y").append(System.lineSeparator());
        sb.append("2.jsnp,4.56,N").append(System.lineSeparator());

        Path csvPath = dir.resolve(name);
        Files.writeString(csvPath, sb.toString());
        return csvPath.toFile();
    }

    private File createLargeTestCsv(Path dir, String name) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("File,Feature1,Feature2,Truth").append(System.lineSeparator());
        for (int i = 1; i <= 50; i++) {
            double f1 = Math.random() * 10;
            double f2 = Math.random() * 5;
            String truth = (f1 + f2) > 7.5 ? "Y" : "N";
            sb.append(i).append(".jsnp,")
              .append(String.format("%.2f", f1)).append(",")
              .append(String.format("%.2f", f2)).append(",")
              .append(truth).append(System.lineSeparator());
        }

        Path csvPath = dir.resolve(name);
        Files.writeString(csvPath, sb.toString());
        return csvPath.toFile();
    }

    private File createBalancedCsv(Path dir, String name) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("File,Feature1,Feature2,Truth").append(System.lineSeparator());
        for (int i = 1; i <= 40; i++) {
            double f1 = i * 0.5;
            double f2 = i * 0.3;
            String truth = i % 2 == 0 ? "Y" : "N";
            sb.append(i).append(".jsnp,")
              .append(String.format("%.2f", f1)).append(",")
              .append(String.format("%.2f", f2)).append(",")
              .append(truth).append(System.lineSeparator());
        }

        Path csvDir = dir.resolve(name);
        Files.writeString(csvDir, sb.toString());
        return csvDir.toFile();
    }

    private File createCsvWithoutFileColumn(Path dir, String name) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("Feature1,Feature2,Truth").append(System.lineSeparator());
        sb.append("1.0,2.0,Y").append(System.lineSeparator());
        sb.append("3.0,4.0,N").append(System.lineSeparator());

        Path csvPath = dir.resolve(name);
        Files.writeString(csvPath, sb.toString());
        return csvPath.toFile();
    }
}
