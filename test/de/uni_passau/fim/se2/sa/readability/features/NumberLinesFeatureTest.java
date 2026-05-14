package de.uni_passau.fim.se2.sa.readability.features;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

// LLM-assisted test implementation.
class NumberLinesFeatureTest {

    @Test
    void countsLinesIncludingEmptyAndComments() {
        String snippet = String.join(System.lineSeparator(),
                "public void m(){",
                "    int x = 1;",
                "",
                "    // comment line",
                "    x++;",
                "}"
        );

        NumberLinesFeature feature = new NumberLinesFeature();
        assertEquals(6, feature.computeMetric(snippet));
    }

    @Test
    void returnsZeroForEmptySnippet() {
        NumberLinesFeature feature = new NumberLinesFeature();
        assertEquals(0, feature.computeMetric(""));
    }

    @Test
    void returnsZeroForNullSnippet() {
        NumberLinesFeature feature = new NumberLinesFeature();
        assertEquals(0, feature.computeMetric(null));
    }

    @Test
    void identifierMatchesSpec() {
        NumberLinesFeature feature = new NumberLinesFeature();
        assertEquals("NumberLines", feature.getIdentifier());
    }
}
