package de.uni_passau.fim.se2.sa.readability.features;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HalsteadVolumeFeatureTest {

    private final HalsteadVolumeFeature feature = new HalsteadVolumeFeature();

    @Test
    void testNullSnippetReturnsZero() {
        assertEquals(0.0, feature.computeMetric(null));
    }

    @Test
    void testEmptySnippetReturnsZero() {
        assertEquals(0.0, feature.computeMetric(""));
    }

    @Test
    void testSimpleAssignmentSnippet() {
        double volume = feature.computeMetric("int x = 10;");
        assertTrue(volume > 0.0, "Volume should be positive for code with operands");
    }

    @Test
    void testEmptyMethodReturnsNaN() {
        double volume = feature.computeMetric("void m(){}");
        assertTrue(Double.isNaN(volume), "Volume should be NaN when no operators/operands");
    }

    @Test
    void testSnippetWithOperators() {
        double volume = feature.computeMetric("void m(){int x = 10; x = x + 1;}");
        assertTrue(volume > 0.0, "Volume should be positive for code with operators and operands");
    }

    @Test
    void testExactVolumeForSimpleSnippet() {
        double volume = feature.computeMetric("int x = 10;");
        assertEquals(3.0 * Math.log(3) / Math.log(2), volume, 0.1,
                "V = N * log2(n). n=3 (ASSIGNMENT,x,10), N=3, V=3*log2(3)");
    }

    @Test
    void testExactVolumeForSnippetWithOperator() {
        double volume = feature.computeMetric("void m(){x = 1;}");
        assertTrue(volume > 2.0, "Volume should be > 2.0 when operators present");
        assertTrue(volume < 10.0, "Volume should be a reasonable value");
    }

    @Test
    void testVolumeWithThreeUniqueOperandsAndOperators() {
        double volume = feature.computeMetric("void m(){int x = 10; x = x + 1;}");
        assertTrue(volume > 5.0, "Snippet with both operators and operands should have volume > 5.0");
    }

    @Test
    void testInvalidSnippetReturnsZero() {
        double volume = feature.computeMetric("not valid java @@@");
        assertEquals(0.0, volume);
    }

    @Test
    void testGetIdentifier() {
        assertEquals("HalsteadVolume", feature.getIdentifier());
    }
}
