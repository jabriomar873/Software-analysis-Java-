package de.uni_passau.fim.se2.sa.readability.utils;

import de.uni_passau.fim.se2.sa.readability.features.FeatureMetric;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

public class Preprocess {

    private static final double TRUTH_THRESHOLD = 3.6;

    public static void collectCSVBody(Path sourceDir, File truth, StringBuilder csv, List<FeatureMetric> featureMetrics) throws IOException {
        Map<Integer, Double> truthMap = parseTruthFile(truth);

        List<File> snippetFiles = new ArrayList<>();
        try (Stream<Path> stream = Files.list(sourceDir)) {
            stream.filter(p -> p.toString().endsWith(".jsnp"))
                  .map(Path::toFile)
                  .forEach(snippetFiles::add);
        }

        snippetFiles.sort(Comparator.comparingInt(f ->
            Integer.parseInt(f.getName().replace(".jsnp", ""))));

        for (File file : snippetFiles) {
            String filename = file.getName();
            int snippetIndex = Integer.parseInt(filename.replace(".jsnp", ""));
            String content = Files.readString(file.toPath());

            double truthValue = truthMap.getOrDefault(snippetIndex, 0.0);
            String truthLabel = truthValue >= TRUTH_THRESHOLD ? "Y" : "N";

            StringBuilder row = new StringBuilder();
            row.append(filename);
            for (FeatureMetric metric : featureMetrics) {
                double value = metric.computeMetric(content);
                BigDecimal bd = BigDecimal.valueOf(value);
                bd = bd.setScale(2, RoundingMode.HALF_UP);
                row.append(String.format(Locale.US, ",%.2f", bd.doubleValue()));
            }
            row.append(",").append(truthLabel);
            row.append(System.lineSeparator());
            csv.append(row);
        }
    }

    private static Map<Integer, Double> parseTruthFile(File truth) throws IOException {
        Map<Integer, Double> truthMap = new HashMap<>();
        List<String> lines = Files.readAllLines(truth.toPath());
        if (lines.isEmpty()) {
            return truthMap;
        }

        for (String line : lines) {
            if (line.startsWith("Mean")) {
                String[] parts = line.split(",");
                for (int i = 1; i < parts.length; i++) {
                    int snippetIndex = i;
                    double meanScore = Double.parseDouble(parts[i]);
                    truthMap.put(snippetIndex, meanScore);
                }
                break;
            }
        }
        return truthMap;
    }
}
