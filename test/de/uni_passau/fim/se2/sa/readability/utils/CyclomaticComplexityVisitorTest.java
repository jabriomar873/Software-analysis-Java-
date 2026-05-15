package de.uni_passau.fim.se2.sa.readability.utils;

import com.github.javaparser.ast.body.BodyDeclaration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CyclomaticComplexityVisitorTest {

    @Test
    void testEmptyMethodReturnsOne() throws Exception {
        String snippet = "void m(){}";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        body.accept(visitor, null);
        assertEquals(1, visitor.getComplexity());
    }

    @Test
    void testIfStatementReturnsTwo() throws Exception {
        String snippet = "void m(){if(true){}}";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        body.accept(visitor, null);
        assertEquals(2, visitor.getComplexity());
    }

    @Test
    void testIfElseReturnsTwo() throws Exception {
        String snippet = "void m(){if(true){}else{}}";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        body.accept(visitor, null);
        assertEquals(2, visitor.getComplexity());
    }

    @Test
    void testForLoopReturnsTwo() throws Exception {
        String snippet = "void m(){for(int i=0;i<10;i++){}}";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        body.accept(visitor, null);
        assertEquals(2, visitor.getComplexity());
    }

    @Test
    void testWhileLoopReturnsTwo() throws Exception {
        String snippet = "void m(){while(true){}}";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        body.accept(visitor, null);
        assertEquals(2, visitor.getComplexity());
    }

    @Test
    void testDoWhileReturnsTwo() throws Exception {
        String snippet = "void m(){do{}while(true);}";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        body.accept(visitor, null);
        assertEquals(2, visitor.getComplexity());
    }

    @Test
    void testForEachReturnsTwo() throws Exception {
        String snippet = "void m(){for(int x : new int[]{}){}}";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        body.accept(visitor, null);
        assertEquals(2, visitor.getComplexity());
    }

    @Test
    void testCatchClauseReturnsTwo() throws Exception {
        String snippet = "void m(){try{}catch(Exception e){}}";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        body.accept(visitor, null);
        assertEquals(2, visitor.getComplexity());
    }

    @Test
    void testTryFinallyReturnsOne() throws Exception {
        String snippet = "void m(){try{}finally{}}";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        body.accept(visitor, null);
        assertEquals(1, visitor.getComplexity());
    }

    @Test
    void testConditionalExprReturnsTwo() throws Exception {
        String snippet = "int m(){return true?1:0;}";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        body.accept(visitor, null);
        assertEquals(2, visitor.getComplexity());
    }

    @Test
    void testAndOperatorInIfReturnsThree() throws Exception {
        String snippet = "void m(){if(true&&true){}}";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        body.accept(visitor, null);
        assertEquals(3, visitor.getComplexity());
    }

    @Test
    void testOrOperatorInIfReturnsThree() throws Exception {
        String snippet = "void m(){if(true||false){}}";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        body.accept(visitor, null);
        assertEquals(3, visitor.getComplexity());
    }

    @Test
    void testAndOperatorAloneAddsOne() throws Exception {
        String snippet = "void m(){boolean b = true && false;}";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        body.accept(visitor, null);
        assertEquals(2, visitor.getComplexity());
    }

    @Test
    void testNestedTernary() throws Exception {
        String snippet = "int m(){int x=0;return x>0?(x>5?1:0):-1;}";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        body.accept(visitor, null);
        assertEquals(3, visitor.getComplexity());
    }

    @Test
    void testNestedAndOperator() throws Exception {
        String snippet = "void m(){boolean a=true,b=true,c=true;if(a&&b&&c){}}";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        body.accept(visitor, null);
        assertEquals(4, visitor.getComplexity());
    }

    @Test
    void testSwitchWithCases() throws Exception {
        String snippet = "void m(){int x=1;switch(x){case 1:break;case 2:break;default:break;}}";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        body.accept(visitor, null);
        assertEquals(3, visitor.getComplexity());
    }

    @Test
    void testNestedStructures() throws Exception {
        String snippet = "void m(){for(int i=0;i<10;i++){if(i>5){while(true){break;}}}}";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        body.accept(visitor, null);
        assertEquals(4, visitor.getComplexity());
    }

    @Test
    void testForLoopWithConditionalExpr() throws Exception {
        String snippet = "void m(){for(int i=0;i<(true?10:20);i++){}}";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        body.accept(visitor, null);
        assertEquals(3, visitor.getComplexity());
    }

    @Test
    void testWhileWithNestedIf() throws Exception {
        String snippet = "void m(){while(true){if(true){}}}";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        body.accept(visitor, null);
        assertEquals(3, visitor.getComplexity());
    }

    @Test
    void testDoWhileWithNestedIf() throws Exception {
        String snippet = "void m(){do{if(true){}}while(true);}";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        body.accept(visitor, null);
        assertEquals(3, visitor.getComplexity());
    }

    @Test
    void testForEachWithNestedIf() throws Exception {
        String snippet = "void m(){for(int x : new int[]{}){if(true){}}}";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        body.accept(visitor, null);
        assertEquals(3, visitor.getComplexity());
    }

    @Test
    void testCatchWithNestedIf() throws Exception {
        String snippet = "void m(){try{}catch(Exception e){if(true){}}}";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        body.accept(visitor, null);
        assertEquals(3, visitor.getComplexity());
    }

    @Test
    void testSwitchCaseWithNestedIf() throws Exception {
        String snippet = "void m(){int x=1;switch(x){case 1:if(true){}break;default:break;}}";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        body.accept(visitor, null);
        assertEquals(3, visitor.getComplexity());
    }

    @Test
    void testConditionalExprWithNestedTernary() throws Exception {
        String snippet = "int m(){return true?1:false?2:3;}";
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        body.accept(visitor, null);
        assertEquals(3, visitor.getComplexity());
    }
}
