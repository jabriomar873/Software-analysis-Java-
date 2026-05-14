package de.uni_passau.fim.se2.sa.readability.features;

import com.github.javaparser.JavaToken;
import com.github.javaparser.ParseException;
import com.github.javaparser.TokenRange;
import com.github.javaparser.ast.body.BodyDeclaration;
import de.uni_passau.fim.se2.sa.readability.utils.Parser;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// LLM-assisted test implementation.
class TokenEntropyFeatureTest {

    @Test
    void matchesTokenEntropyComputation() throws ParseException {
        String snippet = "public void m(){int b=1;}";

        TokenEntropyFeature feature = new TokenEntropyFeature();
        double actual = feature.computeMetric(snippet);
        double expected = computeEntropyFromTokens(snippet);

        assertEquals(expected, actual, 1.0e-10);
    }

    @Test
    void entropyIncreasesWithMoreDiverseTokens() {
        String simple = "public void m(){int b=1;}";
        String diverse = "public void m(){int b=1; int c=2; String s=\"x\";}";

        TokenEntropyFeature feature = new TokenEntropyFeature();
        double simpleEntropy = feature.computeMetric(simple);
        double diverseEntropy = feature.computeMetric(diverse);

        assertTrue(diverseEntropy > simpleEntropy);
    }

    private static double computeEntropyFromTokens(String snippet) throws ParseException {
        BodyDeclaration<?> bodyDeclaration = Parser.parseJavaSnippet(snippet);
        TokenRange range = bodyDeclaration.getTokenRange().orElseThrow();

        Map<String, Integer> counts = new HashMap<>();
        int totalTokens = 0;
        for (JavaToken token : range) {
            counts.merge(token.getText(), 1, Integer::sum);
            totalTokens++;
        }

        double entropy = 0.0;
        for (int count : counts.values()) {
            double probability = (double) count / totalTokens;
            entropy -= probability * (Math.log(probability) / Math.log(2));
        }

        return entropy;
    }

    @Test
    void identifierMatchesSpec() {
        TokenEntropyFeature feature = new TokenEntropyFeature();
        assertEquals("TokenEntropy", feature.getIdentifier());
    }
}
