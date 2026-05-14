package de.uni_passau.fim.se2.sa.readability.features;

import com.github.javaparser.JavaToken;
import com.github.javaparser.ParseException;
import com.github.javaparser.TokenRange;
import com.github.javaparser.ast.body.BodyDeclaration;
import de.uni_passau.fim.se2.sa.readability.utils.Parser;

import java.util.HashMap;
import java.util.Map;

public class TokenEntropyFeature extends FeatureMetric {

    /**
     * Computes the entropy metric based on the tokens of the given code snippet.
     * Since we are interested in the readability of code as perceived by a human, tokens also include whitespaces and the like.
     *
     * @return token entropy of the given code snippet.
     */
    @Override
    public double computeMetric(String codeSnippet) {
        if (codeSnippet == null || codeSnippet.isEmpty()) {
            return 0.0;
        }
        try {
            BodyDeclaration<?> ast = Parser.parseJavaSnippet(codeSnippet);
            TokenRange tokenRange = ast.getTokenRange().orElse(null);
            if (tokenRange == null) {
                return 0.0;
            }

            Map<String, Integer> tokenCounts = new HashMap<>();
            int totalTokens = 0;

            for (JavaToken token : tokenRange) {
                if (token.getCategory() == JavaToken.Category.WHITESPACE_NO_EOL || token.getCategory() == JavaToken.Category.EOL) {
                    continue;
                }
                if (token.getKind() == com.github.javaparser.GeneratedJavaParserConstants.EOF) {
                    continue;
                }
                String text = token.getText();
                tokenCounts.merge(text, 1, Integer::sum);
                totalTokens++;
            }

            if (totalTokens == 0) {
                return 0.0;
            }

            double entropy = 0.0;
            for (int count : tokenCounts.values()) {
                double probability = (double) count / totalTokens;
                entropy -= probability * (Math.log(probability) / Math.log(2));
            }

            return entropy;
        } catch (ParseException e) {
            return 0.0;
        }
    }

    @Override
    public String getIdentifier() {
        return "TokenEntropy";
    }
}
