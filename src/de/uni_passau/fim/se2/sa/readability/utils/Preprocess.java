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
        // LLM-assisted: see LLM/implementation_log.md
        if (sourceDir == null || !Files.isDirectory(sourceDir)) {
            throw new IOException("Source directory does not exist.");
        }
        if (truth == null || !truth.isFile()) {
            throw new IOException("Truth file does not exist.");
        }

        Map<Integer, Double> meanScores = loadMeanScores(truth);

        List<Path> snippetFiles;
        try (Stream<Path> stream = Files.list(sourceDir)) {
            snippetFiles = stream
                    .filter(path -> path.getFileName().toString().endsWith(".jsnp"))
                    .sorted(Comparator.comparingInt(path -> parseSnippetIndex(path.getFileName().toString())))
                    .collect(Collectors.toList());
        }

        for (Path snippetFile : snippetFiles) {
            String fileName = snippetFile.getFileName().toString();
            int snippetIndex = parseSnippetIndex(fileName);
            String codeSnippet = Files.readString(snippetFile, StandardCharsets.UTF_8);

            csv.append(fileName);
            for (FeatureMetric featureMetric : featureMetrics) {
                double value = featureMetric.computeMetric(codeSnippet);
                csv.append(String.format(Locale.US, ",%.2f", value));
            }

            Double meanScore = meanScores.get(snippetIndex);
            if (meanScore == null) {
                throw new IOException("Missing truth score for snippet " + snippetIndex);
            }
            String truthLabel = meanScore >= TRUTH_THRESHOLD ? "Y" : "N";
            csv.append(",").append(truthLabel).append(System.lineSeparator());
        }
    }

    private static int parseSnippetIndex(String fileName) {
        // LLM-assisted: see LLM/implementation_log.md
        int dotIndex = fileName.lastIndexOf('.');
        String baseName = dotIndex == -1 ? fileName : fileName.substring(0, dotIndex);
        return Integer.parseInt(baseName);
    }

    private static Map<Integer, Double> loadMeanScores(File truth) throws IOException {
        // LLM-assisted: see LLM/implementation_log.md
        List<String> lines = Files.readAllLines(truth.toPath(), StandardCharsets.UTF_8);
        if (lines.isEmpty()) {
            throw new IOException("Truth file is empty.");
        }

        String meanLine = null;
        for (int i = lines.size() - 1; i >= 0; i--) {
            String line = lines.get(i).trim();
            if (line.startsWith("Mean")) {
                meanLine = line;
                break;
            }
        }

        Map<Integer, Double> meanScores = new HashMap<>();
        if (meanLine != null) {
            String[] parts = meanLine.split(",", -1);
            for (int i = 1; i < parts.length; i++) {
                String value = parts[i].trim();
                if (!value.isEmpty()) {
                    meanScores.put(i, Double.parseDouble(value));
                }
            }
            return meanScores;
        }

        String[] header = lines.get(0).split(",", -1);
        int snippetCount = Math.max(0, header.length - 1);
        double[] sums = new double[snippetCount];
        int[] counts = new int[snippetCount];

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] parts = line.split(",", -1);
            if (parts.length < snippetCount + 1) {
                continue;
            }
            for (int j = 1; j <= snippetCount; j++) {
                String value = parts[j].trim();
                if (!value.isEmpty()) {
                    sums[j - 1] += Double.parseDouble(value);
                    counts[j - 1]++;
                }
            }
        }

        for (int i = 0; i < snippetCount; i++) {
            if (counts[i] > 0) {
                meanScores.put(i + 1, sums[i] / counts[i]);
            }
        }

        return meanScores;
    }
}
