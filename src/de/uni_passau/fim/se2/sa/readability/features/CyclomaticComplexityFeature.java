package de.uni_passau.fim.se2.sa.readability.features;

import com.github.javaparser.ParseException;
import com.github.javaparser.ast.body.BodyDeclaration;
import de.uni_passau.fim.se2.sa.readability.utils.CyclomaticComplexityVisitor;
import de.uni_passau.fim.se2.sa.readability.utils.Parser;

public class CyclomaticComplexityFeature extends FeatureMetric {

    /**
     * Computes the cyclomatic complexity metric based on the given code snippet.
     *
     * @return Cyclomatic complexity of the given code snippet.
     */
    @Override
    public double computeMetric(String codeSnippet) {
        // Implement the CyclomaticComplexityFeature using the CyclomaticComplexityVisitor
        // LLM-assisted: see LLM/implementation_log.md
        if (codeSnippet == null || codeSnippet.isEmpty()) {
            return 1.0;
        }
        try {
            BodyDeclaration<?> parsedSnippet = Parser.parseJavaSnippet(codeSnippet);
            CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
            parsedSnippet.accept(visitor, null);
            return visitor.getComplexity();
        } catch (ParseException e) {
            return 1.0;
        }
    }

    @Override
    public String getIdentifier() {
        return "CyclomaticComplexity";
    }
}