package de.uni_passau.fim.se2.sa.readability.features;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CyclomaticComplexityFeatureTest {

    private final CyclomaticComplexityFeature feature = new CyclomaticComplexityFeature();

    @Test
    void testEmptySnippet() {
        assertEquals(1.0, feature.computeMetric(""));
    }

    @Test
    void testNullSnippet() {
        assertEquals(1.0, feature.computeMetric(null));
    }

    @Test
    void testSimpleLinearMethod() {
        String snippet = "public void test() { int x = 10; }";
        assertEquals(1.0, feature.computeMetric(snippet));
    }

    @Test
    void testMethodWithIf() {
        String snippet = "public void test() { if (true) {} }";
        assertEquals(2.0, feature.computeMetric(snippet));
    }

    @Test
    void testMethodWithIfForCatchTernaryAnd() {
        String snippet = "public void test() {\n" +
                "    if (true) {}\n" +
                "    for (int i = 0; i < 10; i++) {}\n" +
                "    try {} catch (Exception e) {}\n" +
                "    int x = true ? 1 : 2;\n" +
                "    if (true && false) {}\n" +
                "}";
        double complexity = feature.computeMetric(snippet);
        assertEquals(7.0, complexity);
    }

    @Test
    void testInvalidSnippet() {
        assertEquals(1.0, feature.computeMetric("this is not valid java { }"));
    }

    @Test
    void testGetIdentifier() {
        assertEquals("CyclomaticComplexity", feature.getIdentifier());
    }
}
