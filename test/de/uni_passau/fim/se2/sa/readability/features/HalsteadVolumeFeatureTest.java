package de.uni_passau.fim.se2.sa.readability.features;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HalsteadVolumeFeatureTest {

    private final HalsteadVolumeFeature feature = new HalsteadVolumeFeature();

    @Test
    void testEmptySnippet() {
        assertEquals(0.0, feature.computeMetric(""));
    }

    @Test
    void testNullSnippet() {
        assertEquals(0.0, feature.computeMetric(null));
    }

    @Test
    void testHandComputedValue() {
        // snippet: int x = 10;
        // operators: ASSIGNMENT (1), BINARY? no, UNARY? no, CONDITIONAL? no, TYPE_COMPARISON? no
        // Actually int x = 10; has VariableDeclarator with initializer.
        // OperatorVisitor: AssignExpr is not present for variable declaration with initializer.
        // Wait, AssignExpr is only for assignment expressions like x = 10.
        // VariableDeclarator with initializer is handled by OperandVisitor but not OperatorVisitor.
        // Let's use a snippet with explicit assignment:
        String snippet = "public void test() { int x = 10; x = x + 1; }";
        double value = feature.computeMetric(snippet);
        assertTrue(value > 0);
    }

    @Test
    void testNoOperatorsOrOperands() {
        // method with just a declaration and no initializer, no operators
        String snippet = "public void test() { int x; }";
        assertEquals(0.0, feature.computeMetric(snippet));
    }

    @Test
    void testExactHalsteadValue() {
        // snippet: public void test() { x = 1; }
        // operators: ASSIGNMENT (1) -> N1=1, n1=1
        // operands: x (1), 1 (1) -> N2=2, n2=2
        // N = 3, n = 3
        // V = 3 * log2(3)
        String snippet = "public void test() { x = 1; }";
        double expected = 3.0 * (Math.log(3) / Math.log(2));
        assertEquals(expected, feature.computeMetric(snippet), 1e-10);
    }

    @Test
    void testGetIdentifier() {
        assertEquals("HalsteadVolume", feature.getIdentifier());
    }
}
