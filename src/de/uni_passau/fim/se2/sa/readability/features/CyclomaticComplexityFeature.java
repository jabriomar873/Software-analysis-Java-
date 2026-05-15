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
        // LLM-assisted implementation.
        BodyDeclaration<?> bodyDeclaration;
        try {
            bodyDeclaration = Parser.parseJavaSnippet(codeSnippet);
        } catch (ParseException e) {
            throw new IllegalArgumentException("Could not parse code snippet", e);
        }

        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        bodyDeclaration.accept(visitor, null);
        return visitor.getComplexity() + 1;
    }

    @Override
    public String getIdentifier() {
        return "CyclomaticComplexity";
    }
}