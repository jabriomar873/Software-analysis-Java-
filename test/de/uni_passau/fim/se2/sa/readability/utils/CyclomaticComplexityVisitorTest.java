package de.uni_passau.fim.se2.sa.readability.utils;

import com.github.javaparser.ast.body.BodyDeclaration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CyclomaticComplexityVisitorTest {

    @Test
    void testLinearMethod() throws Exception {
        String snippet = "public void test() { int x = 10; }";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        ast.accept(visitor, null);
        assertEquals(1, visitor.getComplexity());
    }

    @Test
    void testIfWithoutElse() throws Exception {
        String snippet = "public void test() { if (true) {} }";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        ast.accept(visitor, null);
        assertEquals(2, visitor.getComplexity());
    }

    @Test
    void testIfWithElse() throws Exception {
        String snippet = "public void test() { if (true) {} else {} }";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        ast.accept(visitor, null);
        assertEquals(2, visitor.getComplexity());
    }

    @Test
    void testIfWithAnd() throws Exception {
        String snippet = "public void test() { if (true && false) {} }";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        ast.accept(visitor, null);
        assertEquals(3, visitor.getComplexity());
    }

    @Test
    void testSwitchWithCasesAndDefault() throws Exception {
        String snippet = "public void test(int x) {\n" +
                "    switch (x) {\n" +
                "        case 1: break;\n" +
                "        case 2: break;\n" +
                "        case 3: break;\n" +
                "        default: break;\n" +
                "    }\n" +
                "}";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        ast.accept(visitor, null);
        assertEquals(4, visitor.getComplexity());
    }

    @Test
    void testNestedForAndIf() throws Exception {
        String snippet = "public void test() {\n" +
                "    for (int i = 0; i < 10; i++) {\n" +
                "        if (i > 5) {}\n" +
                "    }\n" +
                "}";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        ast.accept(visitor, null);
        assertEquals(3, visitor.getComplexity());
    }

    @Test
    void testTryCatchFinally() throws Exception {
        String snippet = "public void test() {\n" +
                "    try {\n" +
                "        int x = 1;\n" +
                "    } catch (Exception e) {\n" +
                "    } finally {\n" +
                "    }\n" +
                "}";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        ast.accept(visitor, null);
        assertEquals(2, visitor.getComplexity());
    }

    @Test
    void testTernary() throws Exception {
        String snippet = "public void test() { int x = true ? 1 : 2; }";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        ast.accept(visitor, null);
        assertEquals(2, visitor.getComplexity());
    }

    @Test
    void testWhileAndDoWhile() throws Exception {
        String snippet = "public void test() {\n" +
                "    while (true) {}\n" +
                "    do {} while (true);\n" +
                "}";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        ast.accept(visitor, null);
        assertEquals(3, visitor.getComplexity());
    }

    @Test
    void testForEach() throws Exception {
        String snippet = "public void test() { for (int x : list) {} }";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        ast.accept(visitor, null);
        assertEquals(2, visitor.getComplexity());
    }

    @Test
    void testOrOperator() throws Exception {
        String snippet = "public void test() { if (true || false) {} }";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        ast.accept(visitor, null);
        assertEquals(3, visitor.getComplexity());
    }

    @Test
    void testNestedDoWhileIf() throws Exception {
        String snippet = "public void test() { do { if (true) {} } while (true); }";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        ast.accept(visitor, null);
        assertEquals(3, visitor.getComplexity());
    }

    @Test
    void testNestedWhileIf() throws Exception {
        String snippet = "public void test() { while (true) { if (true) {} } }";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        ast.accept(visitor, null);
        assertEquals(3, visitor.getComplexity());
    }

    @Test
    void testNestedForEachIf() throws Exception {
        String snippet = "public void test() { for (int x : list) { if (true) {} } }";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        ast.accept(visitor, null);
        assertEquals(3, visitor.getComplexity());
    }

    @Test
    void testNestedCatchIf() throws Exception {
        String snippet = "public void test() { try {} catch (Exception e) { if (true) {} } }";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        ast.accept(visitor, null);
        assertEquals(3, visitor.getComplexity());
    }

    @Test
    void testNestedSwitchIf() throws Exception {
        String snippet = "public void test(int x) { switch (x) { case 1: if (true) {} } }";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        ast.accept(visitor, null);
        assertEquals(3, visitor.getComplexity());
    }

    @Test
    void testNestedConditional() throws Exception {
        String snippet = "public void test() { int x = true ? (false ? 1 : 2) : 3; }";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        ast.accept(visitor, null);
        assertEquals(3, visitor.getComplexity());
    }

    @Test
    void testNestedBinary() throws Exception {
        String snippet = "public void test() { if (true && (false || true)) {} }";
        BodyDeclaration<?> ast = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        ast.accept(visitor, null);
        assertEquals(4, visitor.getComplexity());
    }
}
