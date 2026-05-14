package de.uni_passau.fim.se2.sa.readability.utils;

import com.github.javaparser.ParseException;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.BodyDeclaration;
import org.junit.jupiter.api.Test;

class CatchClauseInspectorTest {
    @Test
    void debugCatchClause() throws Exception {
        String snippet = java.nio.file.Files.readString(
            java.nio.file.Path.of("resources/snippets/15.jsnp"));
        BodyDeclaration<?> body = Parser.parseJavaSnippet(snippet);
        for (Node node : body.findAll(com.github.javaparser.ast.stmt.CatchClause.class)) {
            com.github.javaparser.ast.stmt.CatchClause cc = (com.github.javaparser.ast.stmt.CatchClause) node;
            System.out.println("Parameter type: " + cc.getParameter().getType().getClass().getSimpleName());
            System.out.println("Parameter type text: " + cc.getParameter().getType());
            System.out.println("Parameter name: " + cc.getParameter().getName());
            com.github.javaparser.ast.type.Type t = cc.getParameter().getType();
            if (t instanceof com.github.javaparser.ast.type.ClassOrInterfaceType) {
                com.github.javaparser.ast.type.ClassOrInterfaceType ct = (com.github.javaparser.ast.type.ClassOrInterfaceType) t;
                System.out.println("Scope present: " + ct.getScope().isPresent());
                ct.getScope().ifPresent(s -> {
                    System.out.println("Scope type: " + s.getClass().getSimpleName());
                    System.out.println("Scope name: " + s.getName());
                });
            }
        }
    }
}
