package de.uni_passau.fim.se2.sa.readability.utils;

import org.junit.jupiter.api.Test;
import weka.classifiers.Evaluation;
import weka.classifiers.functions.Logistic;
import weka.core.Instances;

import java.io.File;
import java.util.Random;

class LogisticExperimentTest {
    @Test
    void testDifferentSettings() throws Exception {
        Instances dataset = Classify.loadDataset(new File("target/output.csv"));
        dataset.setClassIndex(dataset.numAttributes() - 1);

        double[] ridges = {1e-8, 1e-7, 1e-6, 1e-5, 1e-4, 1e-3};
        int[] maxIts = {-1, 50, 100, 200, 500};

        for (double ridge : ridges) {
            for (int maxIt : maxIts) {
                Logistic classifier = new Logistic();
                classifier.setRidge(ridge);
                if (maxIt > 0) {
                    classifier.setMaxIts(maxIt);
                }
                Evaluation eval = new Evaluation(dataset);
                eval.crossValidateModel(classifier, dataset, 10, new Random(1));
                System.out.println("ridge=" + ridge + " maxIts=" + maxIt + " acc=" + eval.pctCorrect());
            }
        }
    }
}
