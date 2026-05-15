package de.uni_passau.fim.se2.sa.readability.features;

import com.github.javaparser.GeneratedJavaParserConstants;
import com.github.javaparser.JavaToken;
import com.github.javaparser.TokenRange;
import com.github.javaparser.ast.body.BodyDeclaration;
import de.uni_passau.fim.se2.sa.readability.utils.Parser;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class TokenEntropyFeature extends FeatureMetric {

    @Override
    public double computeMetric(String codeSnippet) {
        if (codeSnippet == null || codeSnippet.isEmpty()) {
            return 0.0;
        }
        try {
            BodyDeclaration<?> body = Parser.parseJavaSnippet(codeSnippet);
            Optional<TokenRange> tokenRangeOpt = body.getTokenRange();
            if (tokenRangeOpt.isEmpty()) {
                return 0.0;
            }
            Map<String, Integer> tokenCounts = new HashMap<>();
            int totalTokens = 0;
            for (JavaToken token : tokenRangeOpt.get()) {
                if (token.getCategory() == JavaToken.Category.WHITESPACE_NO_EOL
                        || token.getCategory() == JavaToken.Category.EOL
                        || token.getCategory() == JavaToken.Category.COMMENT) {
                    continue;
                }
                if (token.getKind() == GeneratedJavaParserConstants.EOF) {
                    continue;
                }
                String normalizedToken = String.valueOf(token.getKind());
                tokenCounts.merge(normalizedToken, 1, Integer::sum);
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
        } catch (Exception e) {
            return 0.0;
        }
    }

    @Override
    public String getIdentifier() {
        return "TokenEntropy";
    }
}
