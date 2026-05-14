package de.uni_passau.fim.se2.sa.readability.utils;

import org.junit.jupiter.api.Test;
import weka.classifiers.Evaluation;
import weka.core.Instances;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ClassifyTest {

    @Test
    void testLoadDatasetRemovesFileColumnAndSetsClassIndex() throws IOException {
        Path csv = Files.createTempFile("data", ".csv");
        Files.writeString(csv, "File,Feature1,Feature2,Truth\n" +
                "1.jsnp,1.0,2.0,Y\n" +
                "2.jsnp,3.0,4.0,N\n" +
                "3.jsnp,5.0,6.0,Y\n" +
                "4.jsnp,7.0,8.0,N\n" +
                "5.jsnp,9.0,10.0,Y\n" +
                "6.jsnp,11.0,12.0,N\n" +
                "7.jsnp,13.0,14.0,Y\n" +
                "8.jsnp,15.0,16.0,N\n" +
                "9.jsnp,17.0,18.0,Y\n" +
                "10.jsnp,19.0,20.0,N\n" +
                "11.jsnp,21.0,22.0,Y\n" +
                "12.jsnp,23.0,24.0,N\n");
        csv.toFile().deleteOnExit();

        Instances dataset = Classify.loadDataset(csv.toFile());
        assertEquals(3, dataset.numAttributes());
        assertEquals("Truth", dataset.classAttribute().name());
    }

    @Test
    void testTrainAndEvaluateProducesEvaluation() throws Exception {
        Path csv = Files.createTempFile("data2", ".csv");
        Files.writeString(csv, "File,Feature1,Feature2,Truth\n" +
                "1.jsnp,1.0,2.0,Y\n" +
                "2.jsnp,3.0,4.0,N\n" +
                "3.jsnp,5.0,6.0,Y\n" +
                "4.jsnp,7.0,8.0,N\n" +
                "5.jsnp,9.0,10.0,Y\n" +
                "6.jsnp,11.0,12.0,N\n" +
                "7.jsnp,13.0,14.0,Y\n" +
                "8.jsnp,15.0,16.0,N\n" +
                "9.jsnp,17.0,18.0,Y\n" +
                "10.jsnp,19.0,20.0,N\n" +
                "11.jsnp,21.0,22.0,Y\n" +
                "12.jsnp,23.0,24.0,N\n");
        csv.toFile().deleteOnExit();

        Instances dataset = Classify.loadDataset(csv.toFile());
        Evaluation eval = Classify.trainAndEvaluate(dataset);
        assertNotNull(eval);
        assertTrue(eval.pctCorrect() >= 0.0);
        assertTrue(eval.areaUnderROC(0) >= 0.0);
        assertTrue(eval.fMeasure(0) >= 0.0);
    }
}
