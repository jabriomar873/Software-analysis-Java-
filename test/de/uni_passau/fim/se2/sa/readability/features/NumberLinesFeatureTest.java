package de.uni_passau.fim.se2.sa.readability.features;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NumberLinesFeatureTest {

    private final NumberLinesFeature feature = new NumberLinesFeature();

    @Test
    void testNullSnippet() {
        assertEquals(0.0, feature.computeMetric(null));
    }

    @Test
    void testEmptySnippet() {
        assertEquals(0.0, feature.computeMetric(""));
    }

    @Test
    void testSingleLineNoNewline() {
        assertEquals(1.0, feature.computeMetric("public void test() {}"));
    }

    @Test
    void testMultiLineWithBlankLines() {
        String snippet = "line1\n\nline3\n";
        assertEquals(4.0, feature.computeMetric(snippet));
    }

    @Test
    void testMultiLineWithComments() {
        String snippet = "// comment\npublic void test() {}\n/* another comment */\n";
        assertEquals(4.0, feature.computeMetric(snippet));
    }

    @Test
    void testGetIdentifier() {
        assertEquals("NumberLines", feature.getIdentifier());
    }
}
