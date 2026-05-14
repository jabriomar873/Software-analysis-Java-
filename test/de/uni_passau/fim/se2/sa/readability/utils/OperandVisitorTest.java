package de.uni_passau.fim.se2.sa.readability.utils;

import com.github.javaparser.ast.body.BodyDeclaration;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class OperandVisitorTest {

    @Test
    void testVariableAndLiteral() throws Exception {
        String snippet = "public void test() { int x = 10; }";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        OperandVisitor visitor = new OperandVisitor();
        ast.accept(visitor, null);

        Map<String, Integer> operands = visitor.getOperandsPerMethod();
        assertTrue(operands.containsKey("x"));
        assertTrue(operands.containsKey("10"));
    }

    @Test
    void testUninitializedVariableNotCounted() throws Exception {
        String snippet = "public void test() { int y; }";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        OperandVisitor visitor = new OperandVisitor();
        ast.accept(visitor, null);

        assertFalse(visitor.getOperandsPerMethod().containsKey("y"));
    }

    @Test
    void testFieldAccess() throws Exception {
        String snippet = "public void test() { System.out.println(x); }";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        OperandVisitor visitor = new OperandVisitor();
        ast.accept(visitor, null);

        Map<String, Integer> operands = visitor.getOperandsPerMethod();
        assertTrue(operands.containsKey("System"));
        assertTrue(operands.containsKey("out"));
        assertTrue(operands.containsKey("x"));
    }

    @Test
    void testAllLiterals() throws Exception {
        String snippet = "public void test() {\n" +
                "    boolean b = true;\n" +
                "    char c = 'a';\n" +
                "    int i = 1;\n" +
                "    double d = 1.0;\n" +
                "    long l = 1L;\n" +
                "    String s = \"hello\";\n" +
                "    Object o = null;\n" +
                "}";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        OperandVisitor visitor = new OperandVisitor();
        ast.accept(visitor, null);

        Map<String, Integer> operands = visitor.getOperandsPerMethod();
        assertTrue(operands.containsKey("true"));
        assertTrue(operands.containsKey("'a'"));
        assertTrue(operands.containsKey("1"));
        assertTrue(operands.containsKey("1.0"));
        assertTrue(operands.containsKey("1L"));
        assertTrue(operands.containsKey("\"hello\""));
        assertTrue(operands.containsKey("null"));
    }

    @Test
    void testArrayAccess() throws Exception {
        String snippet = "public void test() { int x = arr[i]; }";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        OperandVisitor visitor = new OperandVisitor();
        ast.accept(visitor, null);

        Map<String, Integer> operands = visitor.getOperandsPerMethod();
        assertTrue(operands.containsKey("arr"));
        assertTrue(operands.containsKey("i"));
    }

    @Test
    void testNestedArrayAccess() throws Exception {
        String snippet = "public void test() { int x = arr[i][j]; }";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        OperandVisitor visitor = new OperandVisitor();
        ast.accept(visitor, null);

        Map<String, Integer> operands = visitor.getOperandsPerMethod();
        assertTrue(operands.containsKey("arr"));
        assertTrue(operands.containsKey("i"));
        assertTrue(operands.containsKey("j"));
    }

    @Test
    void testNestedFieldAccess() throws Exception {
        String snippet = "public void test() { int x = System.out.field; }";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        OperandVisitor visitor = new OperandVisitor();
        ast.accept(visitor, null);

        Map<String, Integer> operands = visitor.getOperandsPerMethod();
        assertTrue(operands.containsKey("field"));
        assertTrue(operands.containsKey("out"));
        assertTrue(operands.containsKey("System"));
    }
}
