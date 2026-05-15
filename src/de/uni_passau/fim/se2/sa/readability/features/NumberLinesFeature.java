package de.uni_passau.fim.se2.sa.readability.features;

public class NumberLinesFeature extends FeatureMetric {

    /**
     * Computes the number of lines of the given code snippet.
     * Since we are interested in determining the readability of a code snippet, this also includes comments.
     *
     * @return source code lines of the given code snippet.
     */
    @Override
    public double computeMetric(String codeSnippet) {
        // LLM-assisted: see LLM/implementation_log.md
        if (codeSnippet == null || codeSnippet.isEmpty()) {
            return 0.0;
        }
        return codeSnippet.split("\n", -1).length;
    }

    @Override
    public String getIdentifier() {
        return "NumberLines";
    }
}
