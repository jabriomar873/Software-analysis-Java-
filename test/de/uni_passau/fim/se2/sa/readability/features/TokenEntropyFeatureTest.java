package de.uni_passau.fim.se2.sa.readability.features;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TokenEntropyFeatureTest {

    private final TokenEntropyFeature feature = new TokenEntropyFeature();

    @Test
    void testEmptySnippet() {
        assertEquals(0.0, feature.computeMetric(""));
    }

    @Test
    void testNullSnippet() {
        assertEquals(0.0, feature.computeMetric(null));
    }

    @Test
    void testAllIdenticalTokens() {
        // Many identical tokens => entropy 0
        String snippet = "int x = 1;\nint x = 1;\nint x = 1;";
        double entropy = feature.computeMetric(snippet);
        assertEquals(0.0, entropy, 0.01);
    }

    @Test
    void testDiverseTokensHigherEntropy() {
        String snippet1 = "public void test() { int x = 1; int x = 1; int x = 1; }";
        String snippet2 = "public void test() { int a = 1; double b = 2.0; String c = \"hello\"; }";
        double entropy1 = feature.computeMetric(snippet1);
        double entropy2 = feature.computeMetric(snippet2);
        assertTrue(entropy2 > entropy1);
    }

    @Test
    void testExactEntropy() {
        // 11 unique tokens => entropy = log2(11)
        String snippet = "public void test() { x = 1; }";
        double expected = Math.log(11) / Math.log(2);
        assertEquals(expected, feature.computeMetric(snippet), 1e-10);
    }

    @Test
    void testGetIdentifier() {
        assertEquals("TokenEntropy", feature.getIdentifier());
    }
}
