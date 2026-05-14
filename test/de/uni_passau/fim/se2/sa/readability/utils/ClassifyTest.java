package de.uni_passau.fim.se2.sa.readability.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import weka.classifiers.Evaluation;
import weka.classifiers.functions.Logistic;
import weka.core.Instances;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

// LLM-assisted test implementation.
class ClassifyTest {

    @TempDir
    Path tempDir;

    @Test
    void loadDatasetSetsClassIndexToLastAttribute() throws IOException {
        Path csv = tempDir.resolve("data.csv");
        writeDataset(csv);

        Instances dataset = Classify.loadDataset(csv.toFile());
        assertEquals(dataset.numAttributes() - 1, dataset.classIndex());
        assertEquals("Truth", dataset.attribute(dataset.numAttributes() - 1).name());
        assertEquals(12, dataset.numInstances());
    }

    @Test
    void trainAndEvaluateMatchesWekaCrossValidation() throws Exception {
        Path csv = tempDir.resolve("data.csv");
        writeDataset(csv);
        Instances dataset = Classify.loadDataset(csv.toFile());

        Evaluation expected = new Evaluation(dataset);
        expected.crossValidateModel(new Logistic(), dataset, 10, new Random(1));

        Evaluation actual = Classify.trainAndEvaluate(dataset);
        assertEquals(expected.pctCorrect(), actual.pctCorrect(), 1.0e-8);
        assertEquals(expected.areaUnderROC(0), actual.areaUnderROC(0), 1.0e-8);
    }

    private static void writeDataset(Path path) throws IOException {
        StringBuilder csv = new StringBuilder();
        csv.append("File,NumberLines,TokenEntropy,Truth").append(System.lineSeparator());
        for (int i = 1; i <= 12; i++) {
            String label = i <= 6 ? "N" : "Y";
            csv.append("Snippet")
                    .append(i)
                    .append(",")
                    .append(i)
                    .append(",")
                    .append(i % 3)
                    .append(",")
                    .append(label)
                    .append(System.lineSeparator());
        }
        Files.writeString(path, csv.toString(), StandardCharsets.UTF_8);
    }
}
