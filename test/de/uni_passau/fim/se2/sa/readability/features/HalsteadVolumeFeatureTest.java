package de.uni_passau.fim.se2.sa.readability.features;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

// LLM-assisted test implementation.
class HalsteadVolumeFeatureTest {

    @Test
    void computesExpectedHalsteadVolume() {
        String snippet = String.join(System.lineSeparator(),
                "public void m(){",
                "    int x = 1;",
                "    int y = x + 2;",
                "}"
        );

        HalsteadVolumeFeature feature = new HalsteadVolumeFeature();
        double actual = feature.computeMetric(snippet);

        int totalOperators = 3; // two assignments + one binary
        int totalOperands = 5; // x, 1, y, x, 2
        int uniqueOperators = 2; // assignment, binary
        int uniqueOperands = 4; // x, y, 1, 2
        int programLength = totalOperators + totalOperands;
        int programVocabulary = uniqueOperators + uniqueOperands;
        double expected = programLength * (Math.log(programVocabulary) / Math.log(2));

        assertEquals(expected, actual, 1.0e-6);
    }

    @Test
    void returnsZeroForEmptyBody() {
        HalsteadVolumeFeature feature = new HalsteadVolumeFeature();
        assertEquals(0, feature.computeMetric("public void m(){}"));
    }

    @Test
    void identifierMatchesSpec() {
        HalsteadVolumeFeature feature = new HalsteadVolumeFeature();
        assertEquals("HalsteadVolume", feature.getIdentifier());
    }
}
