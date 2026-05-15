package de.uni_passau.fim.se2.sa.readability.features;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TokenEntropyFeatureTest {

    private final TokenEntropyFeature feature = new TokenEntropyFeature();

    @Test
    void testNullSnippetReturnsZero() {
        assertEquals(0.0, feature.computeMetric(null));
    }

    @Test
    void testEmptySnippetReturnsZero() {
        assertEquals(0.0, feature.computeMetric(""));
    }

    @Test
    void testSimpleSnippetReturnsPositiveEntropy() {
        double entropy = feature.computeMetric("int x = 10;");
        assertTrue(entropy > 0.0, "Entropy should be positive for valid code");
    }

    @Test
    void testSnippetWithRepeatedTokens() {
        double entropy = feature.computeMetric("int a = 1;");
        assertTrue(entropy > 0.0, "Even simple snippet should have positive entropy");
    }

    @Test
    void testSnippetWithComments() {
        double entropy = feature.computeMetric("// this is a comment\nint x = 10;");
        assertTrue(entropy > 0.0, "Entropy should be positive for code with comments");
    }

    @Test
    void testEntropyForKnownSnippet() {
        double entropy = feature.computeMetric("int x = 10;");
        double expected = Math.log(5) / Math.log(2);
        assertEquals(expected, entropy, 0.01,
                "H = log2(5) for 5 unique tokens each count 1");
    }

    @Test
    void testInvalidSnippetReturnsZero() {
        double entropy = feature.computeMetric("this is not valid java code @@@");
        assertEquals(0.0, entropy);
    }

    @Test
    void testGetIdentifier() {
        assertEquals("TokenEntropy", feature.getIdentifier());
    }
}
