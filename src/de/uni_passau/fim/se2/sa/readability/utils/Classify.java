package de.uni_passau.fim.se2.sa.readability.utils;

import weka.classifiers.Evaluation;
import weka.classifiers.functions.Logistic;
import weka.core.Instances;
import weka.core.converters.CSVLoader;

import java.io.File;
import java.io.IOException;
import java.util.Random;

public class Classify {

    public static Instances loadDataset(File data) throws IOException {
        CSVLoader loader = new CSVLoader();
        loader.setSource(data);
        Instances instances = loader.getDataSet();
        for (int i = 0; i < instances.numAttributes(); i++) {
            if (instances.attribute(i).name().equalsIgnoreCase("File")) {
                instances.deleteAttributeAt(i);
                break;
            }
        }
        instances.setClassIndex(instances.numAttributes() - 1);
        return instances;
    }

    public static Evaluation trainAndEvaluate(Instances dataset) throws Exception {
        Logistic classifier = new Logistic();
        Evaluation evaluation = new Evaluation(dataset);
        evaluation.crossValidateModel(classifier, dataset, 10, new Random(1));
        return evaluation;
    }
}
