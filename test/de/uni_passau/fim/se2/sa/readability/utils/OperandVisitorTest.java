package de.uni_passau.fim.se2.sa.readability.utils;

import com.github.javaparser.ParseException;
import com.github.javaparser.ast.body.BodyDeclaration;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

// LLM-assisted test implementation.
class OperandVisitorTest {

    @Test
    void countsOperandsAndLiterals() throws ParseException {
        String snippet = String.join(System.lineSeparator(),
                "public void m(){",
                "    int x = 10;",
                "    int y;",
                "    int[] arr = new int[]{1,2};",
                "    int z = arr[0];",
            "    int value = getArr()[1];",
                "    System.out.println(x);",
                "    Object obj = null;",
                "    char c = 'a';",
                "    boolean flag = true;",
            "    long l = 99L;",
            "    double d = 1.5;",
            "    String s = \"hi\";",
                "}"
        );

        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        OperandVisitor visitor = new OperandVisitor();
        body.accept(visitor, null);

        Map<String, Integer> operands = visitor.getOperandsPerMethod();
        assertEquals(2, operands.getOrDefault("x", 0));
        assertFalse(operands.containsKey("y"));
        assertEquals(2, operands.getOrDefault("arr", 0));
        assertEquals(1, operands.getOrDefault("arr[0]", 0));
        assertEquals(1, operands.getOrDefault("getArr()[1]", 0));
        assertEquals(1, operands.getOrDefault("System", 0));
        assertEquals(1, operands.getOrDefault("out", 0));
        assertEquals(1, operands.getOrDefault("10", 0));
        assertEquals(1, operands.getOrDefault("0", 0));
        assertEquals(2, operands.getOrDefault("1", 0));
        assertEquals(1, operands.getOrDefault("null", 0));
        assertEquals(1, operands.getOrDefault("true", 0));
        assertEquals(1, operands.getOrDefault("a", 0));
        assertEquals(1, operands.getOrDefault("99L", 0));
        assertEquals(1, operands.getOrDefault("1.5", 0));
        assertEquals(1, operands.getOrDefault("hi", 0));
    }

    @Test
    void countsFieldAccessInArrayAccess() throws ParseException {
        String snippet = String.join(System.lineSeparator(),
                "public void m(){",
                "    int z = obj.field[0];",
                "}"
        );

        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        OperandVisitor visitor = new OperandVisitor();
        body.accept(visitor, null);

        Map<String, Integer> operands = visitor.getOperandsPerMethod();
        assertEquals(1, operands.getOrDefault("obj", 0));
        assertEquals(1, operands.getOrDefault("field", 0));
        assertEquals(1, operands.getOrDefault("obj.field[0]", 0));
        assertEquals(1, operands.getOrDefault("0", 0));
    }
}
