package de.uni_passau.fim.se2.sa.readability.utils;

import de.uni_passau.fim.se2.sa.readability.features.FeatureMetric;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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
        // LLM-assisted implementation.
        Map<Integer, Double> truthScores = loadTruthScores(truth);

        List<Path> snippetFiles;
        try (Stream<Path> stream = Files.list(sourceDir)) {
            snippetFiles = stream
                    .filter(path -> Files.isRegularFile(path))
                    .filter(path -> path.getFileName().toString().endsWith(".jsnp"))
                    .sorted(Comparator
                            .comparingInt((Path path) -> extractSnippetIndex(path.getFileName().toString()))
                            .thenComparing(path -> path.getFileName().toString()))
                    .collect(Collectors.toList());
        }

        for (Path snippetFile : snippetFiles) {
            String fileName = snippetFile.getFileName().toString();
            int snippetIndex = extractSnippetIndex(fileName);
            Double meanScore = truthScores.get(snippetIndex);
            if (meanScore == null) {
                throw new IOException("Missing truth score for snippet " + fileName);
            }

            String codeSnippet = Files.readString(snippetFile);

            csv.append(fileName);
            for (FeatureMetric featureMetric : featureMetrics) {
                double value = featureMetric.computeMetric(codeSnippet);
                csv.append(String.format(Locale.US, ",%.2f", value));
            }

            String truthValue = meanScore >= TRUTH_THRESHOLD ? "Y" : "N";
            csv.append(",").append(truthValue).append(System.lineSeparator());
        }
    }

    private static Map<Integer, Double> loadTruthScores(File truth) throws IOException {
        // LLM-assisted implementation.
        List<String> lines = Files.readAllLines(truth.toPath(), StandardCharsets.UTF_8);
        if (lines.isEmpty()) {
            throw new IOException("Truth file is empty");
        }

        String[] headers = lines.get(0).split(",");
        Map<Integer, Integer> columnBySnippet = new HashMap<>();
        int maxSnippet = 0;
        for (int i = 1; i < headers.length; i++) {
            String header = headers[i].trim();
            if (header.toLowerCase(Locale.ROOT).startsWith("snippet")) {
                String indexPart = header.substring("snippet".length());
                try {
                    int snippetIndex = Integer.parseInt(indexPart);
                    columnBySnippet.put(snippetIndex, i);
                    maxSnippet = Math.max(maxSnippet, snippetIndex);
                } catch (NumberFormatException ignored) {
                    // Skip malformed snippet headers.
                }
            }
        }

        double[] sums = new double[maxSnippet + 1];
        int[] counts = new int[maxSnippet + 1];

        for (int row = 1; row < lines.size(); row++) {
            String line = lines.get(row).trim();
            if (line.isEmpty()) {
                continue;
            }

            String[] parts = line.split(",");
            if (parts.length < 2) {
                continue;
            }

            String rowLabel = parts[0].trim();
            if (rowLabel.equalsIgnoreCase("mean")) {
                continue;
            }

            for (Map.Entry<Integer, Integer> entry : columnBySnippet.entrySet()) {
                int snippetIndex = entry.getKey();
                int columnIndex = entry.getValue();
                if (columnIndex >= parts.length) {
                    continue;
                }

                String value = parts[columnIndex].trim();
                if (value.isEmpty()) {
                    continue;
                }

                try {
                    sums[snippetIndex] += Double.parseDouble(value);
                    counts[snippetIndex]++;
                } catch (NumberFormatException ignored) {
                    // Skip malformed numeric entries.
                }
            }
        }

        Map<Integer, Double> means = new HashMap<>();
        for (Map.Entry<Integer, Integer> entry : columnBySnippet.entrySet()) {
            int snippetIndex = entry.getKey();
            if (counts[snippetIndex] > 0) {
                means.put(snippetIndex, sums[snippetIndex] / counts[snippetIndex]);
            }
        }

        return means;
    }

    private static int extractSnippetIndex(String fileName) {
        // LLM-assisted implementation.
        String baseName = fileName;
        if (baseName.endsWith(".jsnp")) {
            baseName = baseName.substring(0, baseName.length() - ".jsnp".length());
        }

        try {
            return Integer.parseInt(baseName);
        } catch (NumberFormatException e) {
            return Integer.MAX_VALUE;
        }
    }
}
