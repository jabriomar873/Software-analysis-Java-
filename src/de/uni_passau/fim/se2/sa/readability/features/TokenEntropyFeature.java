package de.uni_passau.fim.se2.sa.readability.features;

import com.github.javaparser.GeneratedJavaParserConstants;
import com.github.javaparser.JavaToken;
import com.github.javaparser.ParseException;
import com.github.javaparser.TokenRange;
import com.github.javaparser.ast.body.BodyDeclaration;
import de.uni_passau.fim.se2.sa.readability.utils.Parser;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class TokenEntropyFeature extends FeatureMetric {

    /**
     * Computes the entropy metric based on the tokens of the given code snippet.
        * Tokens are derived from the parsed snippet token range and exclude whitespace/EOF tokens.
     *
     * @return token entropy of the given code snippet.
     */
    @Override
    public double computeMetric(String codeSnippet) {
        // LLM-assisted: see LLM/implementation_log.md
        if (codeSnippet == null || codeSnippet.isEmpty()) {
            return 0.0;
        }
        try {
            BodyDeclaration<?> parsedSnippet = Parser.parseJavaSnippet(codeSnippet);
            Optional<TokenRange> tokenRange = parsedSnippet.getTokenRange();
            if (tokenRange.isEmpty()) {
                return 0.0;
            }

            Map<String, Integer> tokenCounts = new HashMap<>();
            int totalTokens = 0;
            for (JavaToken token : tokenRange.get()) {
                if (token.getKind() == GeneratedJavaParserConstants.EOF
                    || token.getText().trim().isEmpty()) {
                    continue;
                }
                tokenCounts.merge(token.getText(), 1, Integer::sum);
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
