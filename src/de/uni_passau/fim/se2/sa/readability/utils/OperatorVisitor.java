package de.uni_passau.fim.se2.sa.readability.utils;

import com.github.javaparser.ast.visitor.VoidVisitorAdapter;
import com.github.javaparser.ast.expr.AssignExpr;
import com.github.javaparser.ast.expr.BinaryExpr;
import com.github.javaparser.ast.expr.ConditionalExpr;
import com.github.javaparser.ast.expr.InstanceOfExpr;
import com.github.javaparser.ast.expr.UnaryExpr;
import com.github.javaparser.ast.body.VariableDeclarator;

import java.util.HashMap;
import java.util.Map;

public class OperatorVisitor extends VoidVisitorAdapter<Void> {

    // LLM-assisted implementation.

    public enum OperatorType {
        ASSIGNMENT,         // x=y
        BINARY,             // x+y
        UNARY,              // -x, ++x
        CONDITIONAL,        // ?
        TYPE_COMPARISON,    // instanceof
    }

    /**
     * Maps operator types to the number of their occurrences in the given code snippet.
     */
    private final Map<OperatorType, Integer> operatorsPerMethod;

    public OperatorVisitor() {
        operatorsPerMethod = new HashMap<>();
    }

    public Map<OperatorType, Integer> getOperatorsPerMethod() {
        return operatorsPerMethod;
    }

    private void increment(OperatorType type) {
        operatorsPerMethod.merge(type, 1, Integer::sum);
    }

    @Override
    public void visit(AssignExpr n, Void arg) {
        increment(OperatorType.ASSIGNMENT);
        super.visit(n, arg);
    }

    @Override
    public void visit(VariableDeclarator n, Void arg) {
        if (n.getInitializer().isPresent()) {
            increment(OperatorType.ASSIGNMENT);
        }
        super.visit(n, arg);
    }

    @Override
    public void visit(BinaryExpr n, Void arg) {
        increment(OperatorType.BINARY);
        super.visit(n, arg);
    }

    @Override
    public void visit(UnaryExpr n, Void arg) {
        increment(OperatorType.UNARY);
        super.visit(n, arg);
    }

    @Override
    public void visit(ConditionalExpr n, Void arg) {
        increment(OperatorType.CONDITIONAL);
        super.visit(n, arg);
    }

    @Override
    public void visit(InstanceOfExpr n, Void arg) {
        increment(OperatorType.TYPE_COMPARISON);
        super.visit(n, arg);
    }
}
