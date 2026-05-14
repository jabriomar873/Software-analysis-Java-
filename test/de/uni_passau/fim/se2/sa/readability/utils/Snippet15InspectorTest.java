package de.uni_passau.fim.se2.sa.readability.utils;

import de.uni_passau.fim.se2.sa.readability.features.HalsteadVolumeFeature;
import org.junit.jupiter.api.Test;

class Snippet15InspectorTest {
    @Test
    void inspectSnippet15() throws Exception {
        String snippet = java.nio.file.Files.readString(
            java.nio.file.Path.of("resources/snippets/15.jsnp"));

        // Operators
        com.github.javaparser.ast.body.BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        OperatorVisitor opVis = new OperatorVisitor();
        body.accept(opVis, null);
        System.out.println("Operators: " + opVis.getOperatorsPerMethod());
        int totalOps = opVis.getOperatorsPerMethod().values().stream().mapToInt(Integer::intValue).sum();
        System.out.println("Total operators: " + totalOps);

        // Operands
        OperandVisitor operandVis = new OperandVisitor();
        body.accept(operandVis, null);
        System.out.println("Operands: " + operandVis.getOperandsPerMethod());
        int totalOperands = operandVis.getOperandsPerMethod().values().stream().mapToInt(Integer::intValue).sum();
        System.out.println("Total operands: " + totalOperands);

        // Halstead
        HalsteadVolumeFeature hv = new HalsteadVolumeFeature();
        double volume = hv.computeMetric(snippet);
        System.out.println("Halstead Volume: " + volume);
    }
}
