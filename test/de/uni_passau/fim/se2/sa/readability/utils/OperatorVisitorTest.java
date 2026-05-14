package de.uni_passau.fim.se2.sa.readability.utils;

import com.github.javaparser.ParseException;
import com.github.javaparser.ast.body.BodyDeclaration;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

// LLM-assisted test implementation.
class OperatorVisitorTest {

    @Test
    void countsAllOperatorTypes() throws ParseException {
        String snippet = String.join(System.lineSeparator(),
                "public void m(int a, int b){",
                "    int x = a + b;",
                "    x++;",
                "    boolean y = a > b ? true : false;",
                "    if (x instanceof Integer) {",
                "        x = x - 1;",
                "    }",
                "}"
        );

        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        OperatorVisitor visitor = new OperatorVisitor();
        body.accept(visitor, null);

        Map<OperatorVisitor.OperatorType, Integer> operators = visitor.getOperatorsPerMethod();
        assertEquals(3, operators.getOrDefault(OperatorVisitor.OperatorType.ASSIGNMENT, 0));
        assertEquals(3, operators.getOrDefault(OperatorVisitor.OperatorType.BINARY, 0));
        assertEquals(1, operators.getOrDefault(OperatorVisitor.OperatorType.UNARY, 0));
        assertEquals(1, operators.getOrDefault(OperatorVisitor.OperatorType.CONDITIONAL, 0));
        assertEquals(1, operators.getOrDefault(OperatorVisitor.OperatorType.TYPE_COMPARISON, 0));
    }

    @Test
    void countsNestedOperators() throws ParseException {
        String snippet = String.join(System.lineSeparator(),
                "public void m(int a, int b){",
                "    int x = -(a + b);",
                "    boolean y = (a + b) instanceof Integer;",
                "    int z = (a > b ? (a && b) : b) + (a - b);",
                "}"
        );

        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        OperatorVisitor visitor = new OperatorVisitor();
        body.accept(visitor, null);

        Map<OperatorVisitor.OperatorType, Integer> operators = visitor.getOperatorsPerMethod();
        assertEquals(3, operators.getOrDefault(OperatorVisitor.OperatorType.ASSIGNMENT, 0));
        assertEquals(6, operators.getOrDefault(OperatorVisitor.OperatorType.BINARY, 0));
        assertEquals(1, operators.getOrDefault(OperatorVisitor.OperatorType.UNARY, 0));
        assertEquals(1, operators.getOrDefault(OperatorVisitor.OperatorType.CONDITIONAL, 0));
        assertEquals(1, operators.getOrDefault(OperatorVisitor.OperatorType.TYPE_COMPARISON, 0));
    }

    @Test
    void ignoresVariableDeclaratorWithoutInitializer() throws ParseException {
        String snippet = String.join(System.lineSeparator(),
                "public void m(){",
                "    int x;",
                "}"
        );

        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        OperatorVisitor visitor = new OperatorVisitor();
        body.accept(visitor, null);

        Map<OperatorVisitor.OperatorType, Integer> operators = visitor.getOperatorsPerMethod();
        assertEquals(0, operators.getOrDefault(OperatorVisitor.OperatorType.ASSIGNMENT, 0));
    }
}
