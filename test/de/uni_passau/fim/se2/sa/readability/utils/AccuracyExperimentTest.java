package de.uni_passau.fim.se2.sa.readability.utils;

import org.junit.jupiter.api.Test;
import weka.classifiers.Evaluation;
import weka.classifiers.functions.Logistic;
import weka.core.Instances;

import java.io.File;
import java.util.Random;

class AccuracyExperimentTest {
    @Test
    void testWithoutFileColumn() throws Exception {
        Instances dataset = Classify.loadDataset(new File("target/output.csv"));
        // Remove File column (index 0)
        dataset.deleteAttributeAt(0);
        dataset.setClassIndex(dataset.numAttributes() - 1);

        Logistic classifier = new Logistic();
        Evaluation eval = new Evaluation(dataset);
        eval.crossValidateModel(classifier, dataset, 10, new Random(1));
        System.out.println("Accuracy without File: " + eval.pctCorrect());
    }

    @Test
    void testWithFileColumn() throws Exception {
        Instances dataset = Classify.loadDataset(new File("target/output.csv"));
        dataset.setClassIndex(dataset.numAttributes() - 1);

        Logistic classifier = new Logistic();
        Evaluation eval = new Evaluation(dataset);
        eval.crossValidateModel(classifier, dataset, 10, new Random(1));
        System.out.println("Accuracy with File: " + eval.pctCorrect());
    }
}
