package de.uni_passau.fim.se2.sa.readability.utils;

import com.github.javaparser.ParseException;
import com.github.javaparser.ast.body.BodyDeclaration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

// LLM-assisted test implementation.
class CyclomaticComplexityVisitorTest {

    @Test
    void countsBranchingConstructs() throws ParseException {
        String snippet = String.join(System.lineSeparator(),
                "public void m(int[] arr, boolean a, boolean b){",
                "    if (a && b) {}",
                "    for (int i = 0; i < 10; i++) {}",
                "    while (a || b) {}",
                "    do {} while (a);",
                "    for (int value : arr) {}",
                "    try {} catch (Exception e) {}",
                "    int y = a ? 1 : 2;",
                "    switch (y) {",
                "        case 1: break;",
                "        case 2: break;",
                "        default: break;",
                "    }",
                "}"
        );

        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        body.accept(visitor, null);

        assertEquals(10, visitor.getComplexity());
    }

    @Test
    void countsNestedBranchingConstructs() throws ParseException {
        String snippet = String.join(System.lineSeparator(),
                "public void m(boolean a, boolean b, int[] arr){",
                "    for (int v : arr) {",
                "        if (a && (b ? (a && b) : b)) {}",
                "    }",
                "    for (int i = 0; i < 1; i++) {",
                "        do { if (a) {} } while (b);",
                "    }",
                "    try {",
                "        if (a ? (a || b) : a) {}",
                "    } catch (Exception e) {",
                "        while (a || b) {}",
                "    }",
                "    switch (a ? 1 : 2) {",
                "        case 1:",
                "            if (b) {}",
                "            break;",
                "    }",
                "}"
        );

        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        CyclomaticComplexityVisitor visitor = new CyclomaticComplexityVisitor();
        body.accept(visitor, null);

                assertEquals(17, visitor.getComplexity());
    }
}
