package de.uni_passau.fim.se2.sa.readability.features;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;

public class NumberLinesFeature extends FeatureMetric {

    /**
     * Computes the number of lines of the given code snippet.
     * Since we are interested in determining the readability of a code snippet, this also includes comments.
     *
     * @return source code lines of the given code snippet.
     */
    @Override
    public double computeMetric(String codeSnippet) {
        // LLM-assisted implementation.
        if (codeSnippet == null || codeSnippet.isEmpty()) {
            return 0;
        }

        int lines = 0;
        try (BufferedReader reader = new BufferedReader(new StringReader(codeSnippet))) {
            while (reader.readLine() != null) {
                lines++;
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not count lines", e);
        }

        return lines;
    }

    @Override
    public String getIdentifier() {
        return "NumberLines";
    }
}
