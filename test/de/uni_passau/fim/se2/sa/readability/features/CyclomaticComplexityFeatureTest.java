package de.uni_passau.fim.se2.sa.readability.features;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

// LLM-assisted test implementation.
class CyclomaticComplexityFeatureTest {

    @Test
    void computesExpectedComplexity() {
        String snippet = String.join(System.lineSeparator(),
                "public void m(int[] arr, boolean a, boolean b){",
                "    if (a && b) {}",
                "    for (int i = 0; i < 10; i++) {}",
                "    while (a || b) {}",
                "    do {} while (a);",
                "    for (int value : arr) {}",
                "    try {} catch (Exception e) {}",
                "    int y = a ? 1 : 2;",
                "    switch (y) {",
                "        case 1: break;",
                "        case 2: break;",
                "        default: break;",
                "    }",
                "}"
        );

        CyclomaticComplexityFeature feature = new CyclomaticComplexityFeature();
        assertEquals(12, feature.computeMetric(snippet));
    }

    @Test
    void identifierMatchesSpec() {
        CyclomaticComplexityFeature feature = new CyclomaticComplexityFeature();
        assertEquals("CyclomaticComplexity", feature.getIdentifier());
    }
}
