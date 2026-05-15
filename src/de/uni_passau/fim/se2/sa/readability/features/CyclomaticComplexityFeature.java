package de.uni_passau.fim.se2.sa.readability.features;

import com.github.javaparser.ast.body.BodyDeclaration;
import de.uni_passau.fim.se2.sa.readability.utils.CyclomaticComplexityVisitor;
import de.uni_passau.fim.se2.sa.readability.utils.Parser;

public class CyclomaticComplexityFeature extends FeatureMetric {

    @Override
    public double computeMetric(String codeSnippet) {
        if (codeSnippet == null || codeSnippet.isEmpty()) {
            return 1.0;
        }
        try {
            BodyDeclaration<?> body = Parser.parseJavaSnippet(codeSnippet);
            CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
            body.accept(visitor, null);
            return visitor.getComplexity();
        } catch (Exception e) {
            return 1.0;
        }
    }

    @Override
    public String getIdentifier() {
        return "CyclomaticComplexity";
    }
}