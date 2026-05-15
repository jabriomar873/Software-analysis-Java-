package de.uni_passau.fim.se2.sa.readability.utils;

import com.github.javaparser.ast.body.BodyDeclaration;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class OperatorVisitorTest {

    @Test
    void testAllOperatorTypes() throws Exception {
        String snippet = "void m() { int a = 1; a = a + b; a = -a; a = (a > 0) ? 1 : 0; if (a instanceof Integer) {} }";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        OperatorVisitor visitor = new OperatorVisitor();
        body.accept(visitor, null);
        Map<OperatorVisitor.OperatorType, Integer> operators = visitor.getOperatorsPerMethod();

        assertTrue(operators.containsKey(OperatorVisitor.OperatorType.ASSIGNMENT),
                "Should contain ASSIGNMENT");
        assertTrue(operators.containsKey(OperatorVisitor.OperatorType.BINARY),
                "Should contain BINARY");
        assertTrue(operators.containsKey(OperatorVisitor.OperatorType.UNARY),
                "Should contain UNARY");
        assertTrue(operators.containsKey(OperatorVisitor.OperatorType.CONDITIONAL),
                "Should contain CONDITIONAL");
        assertTrue(operators.containsKey(OperatorVisitor.OperatorType.TYPE_COMPARISON),
                "Should contain TYPE_COMPARISON");

        assertEquals(4, (int) operators.get(OperatorVisitor.OperatorType.ASSIGNMENT));
        assertTrue(operators.get(OperatorVisitor.OperatorType.BINARY) >= 1);
        assertEquals(1, operators.get(OperatorVisitor.OperatorType.UNARY));
        assertEquals(1, operators.get(OperatorVisitor.OperatorType.CONDITIONAL));
        assertEquals(1, operators.get(OperatorVisitor.OperatorType.TYPE_COMPARISON));
    }

    @Test
    void testNoOperators() throws Exception {
        String snippet = "void m(){}";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        OperatorVisitor visitor = new OperatorVisitor();
        body.accept(visitor, null);
        Map<OperatorVisitor.OperatorType, Integer> operators = visitor.getOperatorsPerMethod();
        assertTrue(operators.isEmpty(), "Should have no operators");
    }

    @Test
    void testMultipleAssignments() throws Exception {
        String snippet = "void m() { a = 1; b = 2; }";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        OperatorVisitor visitor = new OperatorVisitor();
        body.accept(visitor, null);
        Map<OperatorVisitor.OperatorType, Integer> operators = visitor.getOperatorsPerMethod();
        assertEquals(2, (int) operators.get(OperatorVisitor.OperatorType.ASSIGNMENT));
    }

    @Test
    void testVariableDeclaratorWithoutInit() throws Exception {
        String snippet = "int x;";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        OperatorVisitor visitor = new OperatorVisitor();
        body.accept(visitor, null);
        Map<OperatorVisitor.OperatorType, Integer> operators = visitor.getOperatorsPerMethod();
        assertFalse(operators.containsKey(OperatorVisitor.OperatorType.ASSIGNMENT),
                "Variable declaration without initializer should not count as assignment");
    }

    @Test
    void testVariableDeclaratorWithOperatorInInit() throws Exception {
        String snippet = "void m(){int x = a + b;}";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        OperatorVisitor visitor = new OperatorVisitor();
        body.accept(visitor, null);
        Map<OperatorVisitor.OperatorType, Integer> operators = visitor.getOperatorsPerMethod();
        assertEquals(1, (int) operators.get(OperatorVisitor.OperatorType.ASSIGNMENT));
        assertEquals(1, (int) operators.get(OperatorVisitor.OperatorType.BINARY));
    }
}
