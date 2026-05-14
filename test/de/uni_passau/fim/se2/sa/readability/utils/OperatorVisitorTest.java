package de.uni_passau.fim.se2.sa.readability.utils;

import com.github.javaparser.ast.body.BodyDeclaration;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class OperatorVisitorTest {

    @Test
    void testAllOperatorTypes() throws Exception {
        String snippet = "public void test() {\n" +
                "    int x = 10;\n" +
                "    x = 5;\n" +
                "    int y = x + 5;\n" +
                "    x++;\n" +
                "    int z = x > 0 ? 1 : 2;\n" +
                "    if (x instanceof Integer) {}\n" +
                "}";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        OperatorVisitor visitor = new OperatorVisitor();
        ast.accept(visitor, null);

        Map<OperatorVisitor.OperatorType, Integer> ops = visitor.getOperatorsPerMethod();
        assertTrue(ops.containsKey(OperatorVisitor.OperatorType.ASSIGNMENT));
        assertTrue(ops.containsKey(OperatorVisitor.OperatorType.BINARY));
        assertTrue(ops.containsKey(OperatorVisitor.OperatorType.UNARY));
        assertTrue(ops.containsKey(OperatorVisitor.OperatorType.CONDITIONAL));
        assertTrue(ops.containsKey(OperatorVisitor.OperatorType.TYPE_COMPARISON));
    }

    @Test
    void testNoOperators() throws Exception {
        String snippet = "public void test() {\n" +
                "    int x;\n" +
                "}";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        OperatorVisitor visitor = new OperatorVisitor();
        ast.accept(visitor, null);
        assertTrue(visitor.getOperatorsPerMethod().isEmpty());
    }

    @Test
    void testOperatorCounts() throws Exception {
        String snippet = "public void test() {\n" +
                "    int x = 10;\n" +
                "    x = x + 1;\n" +
                "    x = x + 2;\n" +
                "}";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        OperatorVisitor visitor = new OperatorVisitor();
        ast.accept(visitor, null);

        Map<OperatorVisitor.OperatorType, Integer> ops = visitor.getOperatorsPerMethod();
        assertEquals(2, ops.get(OperatorVisitor.OperatorType.ASSIGNMENT));
        assertEquals(2, ops.get(OperatorVisitor.OperatorType.BINARY));
    }

    @Test
    void testNestedBinary() throws Exception {
        String snippet = "public void test() { int x = (1 + 2) * 3; }";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        OperatorVisitor visitor = new OperatorVisitor();
        ast.accept(visitor, null);
        assertEquals(2, visitor.getOperatorsPerMethod().get(OperatorVisitor.OperatorType.BINARY));
    }

    @Test
    void testNestedUnaryInstanceOf() throws Exception {
        String snippet = "public void test() { boolean b = !(x instanceof String); }";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        OperatorVisitor visitor = new OperatorVisitor();
        ast.accept(visitor, null);
        assertTrue(visitor.getOperatorsPerMethod().containsKey(OperatorVisitor.OperatorType.UNARY));
        assertTrue(visitor.getOperatorsPerMethod().containsKey(OperatorVisitor.OperatorType.TYPE_COMPARISON));
    }

    @Test
    void testNestedConditionalAssign() throws Exception {
        String snippet = "public void test() { int x = true ? (y = 1) : 2; }";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        OperatorVisitor visitor = new OperatorVisitor();
        ast.accept(visitor, null);
        assertTrue(visitor.getOperatorsPerMethod().containsKey(OperatorVisitor.OperatorType.CONDITIONAL));
        assertTrue(visitor.getOperatorsPerMethod().containsKey(OperatorVisitor.OperatorType.ASSIGNMENT));
    }

    @Test
    void testNestedInstanceOfAssign() throws Exception {
        String snippet = "public void test() { boolean b = (x = obj) instanceof String; }";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        OperatorVisitor visitor = new OperatorVisitor();
        ast.accept(visitor, null);
        assertTrue(visitor.getOperatorsPerMethod().containsKey(OperatorVisitor.OperatorType.TYPE_COMPARISON));
        assertTrue(visitor.getOperatorsPerMethod().containsKey(OperatorVisitor.OperatorType.ASSIGNMENT));
    }
}
