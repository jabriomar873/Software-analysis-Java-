package de.uni_passau.fim.se2.sa.readability.utils;

import org.junit.jupiter.api.Test;
import weka.core.Instances;

import java.io.File;

class DatasetInspectorTest {
    @Test
    void inspectDataset() throws Exception {
        Instances dataset = Classify.loadDataset(new File("target/output.csv"));
        System.out.println("Num attributes: " + dataset.numAttributes());
        for (int i = 0; i < dataset.numAttributes(); i++) {
            System.out.println("Attr " + i + ": " + dataset.attribute(i).name() + " type=" + dataset.attribute(i).type());
        }
        System.out.println("Class index: " + dataset.classIndex());
        System.out.println("Class attribute: " + dataset.classAttribute().name());
    }
}
