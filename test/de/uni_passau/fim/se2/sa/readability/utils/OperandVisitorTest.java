package de.uni_passau.fim.se2.sa.readability.utils;

import com.github.javaparser.ast.body.BodyDeclaration;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class OperandVisitorTest {

    @Test
    void testVariableDeclaratorWithInitializerCountsOperands() throws Exception {
        String snippet = "int x = 10;";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        OperandVisitor visitor = new OperandVisitor();
        body.accept(visitor, null);
        Map<String, Integer> operands = visitor.getOperandsPerMethod();

        assertTrue(operands.containsKey("x"), "x should be counted");
        assertTrue(operands.containsKey("10"), "10 should be counted");
        assertEquals(2, operands.values().stream().mapToInt(Integer::intValue).sum());
    }

    @Test
    void testVariableDeclaratorWithoutInitializerNotCounted() throws Exception {
        String snippet = "int y;";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        OperandVisitor visitor = new OperandVisitor();
        body.accept(visitor, null);
        Map<String, Integer> operands = visitor.getOperandsPerMethod();

        assertFalse(operands.containsKey("y"), "y should NOT be counted without initializer");
    }

    @Test
    void testFieldAccessExpression() throws Exception {
        String snippet = "void m(){System.out.println(x);}";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        OperandVisitor visitor = new OperandVisitor();
        body.accept(visitor, null);
        Map<String, Integer> operands = visitor.getOperandsPerMethod();

        assertTrue(operands.containsKey("System"), "System should be counted");
        assertTrue(operands.containsKey("out"), "out should be counted");
        assertTrue(operands.containsKey("x"), "x should be counted");
        assertEquals(3, operands.values().stream().mapToInt(Integer::intValue).sum(),
                "Should have exactly 3 operands");
    }

    @Test
    void testLiterals() throws Exception {
        String snippet = "void m() { boolean b = true; char c = 'a'; int i = 42; double d = 3.14; long l = 100L; String s = \"hello\"; Object o = null; }";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        OperandVisitor visitor = new OperandVisitor();
        body.accept(visitor, null);
        Map<String, Integer> operands = visitor.getOperandsPerMethod();

        assertTrue(operands.containsKey("true"), "boolean literal should be counted");
        assertTrue(operands.containsKey("42"), "integer literal should be counted");
        assertFalse(operands.containsKey("null"), "null literal should not be counted");
    }

    @Test
    void testArrayAccessExpression() throws Exception {
        String snippet = "void m() { int[] arr = new int[10]; arr[0] = 1; }";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        OperandVisitor visitor = new OperandVisitor();
        body.accept(visitor, null);
        Map<String, Integer> operands = visitor.getOperandsPerMethod();

        assertTrue(operands.containsKey("arr"), "arr should be counted");
        assertTrue(operands.containsKey("0"), "0 index should be counted");
    }

    @Test
    void testMethodWithNoOperands() throws Exception {
        String snippet = "void m(){}";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        OperandVisitor visitor = new OperandVisitor();
        body.accept(visitor, null);
        Map<String, Integer> operands = visitor.getOperandsPerMethod();

        assertTrue(operands.isEmpty(), "Should have no operands in empty method");
    }
}
