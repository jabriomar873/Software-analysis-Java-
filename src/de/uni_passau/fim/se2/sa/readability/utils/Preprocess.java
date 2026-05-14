package de.uni_passau.fim.se2.sa.readability.utils;

import com.google.common.base.Charsets;
import com.google.common.io.Files;
import de.uni_passau.fim.se2.sa.readability.features.FeatureMetric;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

public class Preprocess {

    /**
     * A value of 3.6 splits the Scalabrino Dataset into almost evenly balanced binary classes.
     */
    private static final double TRUTH_THRESHOLD = 3.6;

    /**
     * Traverses through each java snippet in the specified source directory and computes the specified list of feature metrics.
     * Each snippet is then saved together with its extracted feature values and the truth score as one row in the csv.
     * <p>
     * The File column value corresponds to the respective file name.
     * All feature values are rounded to two decimal places.
     * The truth value corresponds to a String that is set to the value "Y" if the mean rater score of a given snippet is greater or equal
     * than the TRUTH_THRESHOLD. Otherwise, if the mean score is lower than the TRUTH_THRESHOLD the truth value String is set to "N".
     *
     * @param sourceDir      the directory containing java snippet (.jsnp) files.
     * @param truth          the ground truth csv file containing the human readability ratings of the code snippets.                       `
     * @param csv            the builder for the csv.
     * @param featureMetrics the list of specified features via the cli.
     * @throws IOException if the source directory or the truth file does not exist.
     */
    public static void collectCSVBody(Path sourceDir, File truth, StringBuilder csv, List<FeatureMetric> featureMetrics) throws IOException {
        Map<Integer, Double> truthScores = parseTruthScores(truth);

        List<File> files = new ArrayList<>(Arrays.asList(Objects.requireNonNull(sourceDir.toFile().listFiles((dir, name) -> name.endsWith(".jsnp")))));
        files.sort(Comparator.comparingInt(f -> Integer.parseInt(f.getName().replace(".jsnp", ""))));

        for (File file : files) {
            String content = Files.asCharSource(file, Charsets.UTF_8).read();
            int snippetIndex = Integer.parseInt(file.getName().replace(".jsnp", ""));
            double meanScore = truthScores.getOrDefault(snippetIndex, 0.0);
            String truthLabel = meanScore >= TRUTH_THRESHOLD ? "Y" : "N";

            csv.append(file.getName());
            for (FeatureMetric metric : featureMetrics) {
                double value = metric.computeMetric(content);
                csv.append(String.format(Locale.US, ",%.2f", value));
            }
            csv.append(",").append(truthLabel).append("\n");
        }
    }

    private static Map<Integer, Double> parseTruthScores(File truth) throws IOException {
        Map<Integer, Double> scores = new HashMap<>();
        List<String> lines = Files.readLines(truth, Charsets.UTF_8);
        if (lines.isEmpty()) {
            return scores;
        }

        String[] headers = lines.get(0).split(",");
        int[] snippetIndices = new int[headers.length];
        int snippetCount = 0;
        for (int j = 1; j < headers.length; j++) {
            String header = headers[j].trim();
            if (header.startsWith("Snippet")) {
                try {
                    snippetIndices[j] = Integer.parseInt(header.substring("Snippet".length()));
                    snippetCount++;
                } catch (NumberFormatException e) {
                    snippetIndices[j] = -1;
                }
            } else {
                snippetIndices[j] = j; // fallback to column index
            }
        }

        List<double[]> allScores = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.startsWith("Mean")) {
                String[] parts = line.split(",");
                for (int j = 1; j < parts.length && j < headers.length; j++) {
                    if (snippetIndices[j] > 0) {
                        try {
                            scores.put(snippetIndices[j], Double.parseDouble(parts[j]));
                        } catch (NumberFormatException e) {
                            scores.put(snippetIndices[j], 0.0);
                        }
                    }
                }
                return scores;
            } else {
                String[] parts = line.split(",");
                double[] row = new double[headers.length];
                for (int j = 1; j < parts.length && j < headers.length; j++) {
                    try {
                        row[j] = Double.parseDouble(parts[j]);
                    } catch (NumberFormatException e) {
                        row[j] = 0.0;
                    }
                }
                allScores.add(row);
            }
        }

        // Compute mean if no explicit Mean row
        for (int j = 1; j < headers.length; j++) {
            if (snippetIndices[j] <= 0) {
                continue;
            }
            double sum = 0.0;
            int count = 0;
            for (double[] row : allScores) {
                sum += row[j];
                count++;
            }
            double mean = count > 0 ? sum / count : 0.0;
            scores.put(snippetIndices[j], mean);
        }

        return scores;
    }
}
