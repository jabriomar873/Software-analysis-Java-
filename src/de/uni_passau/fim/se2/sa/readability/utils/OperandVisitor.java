package de.uni_passau.fim.se2.sa.readability.utils;

import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.*;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;

import java.util.HashMap;
import java.util.Map;

public class OperandVisitor extends VoidVisitorAdapter<Void> {

    /**
     * Maps operand names to the number of their occurrences in the given code snippet.
     */
    private final Map<String, Integer> operandsPerMethod;

    public OperandVisitor() {
        operandsPerMethod = new HashMap<>();
    }

    public Map<String, Integer> getOperandsPerMethod() {
        return operandsPerMethod;
    }

    private void countOperand(String name) {
        operandsPerMethod.merge(name, 1, Integer::sum);
    }

    @Override
    public void visit(BooleanLiteralExpr n, Void arg) {
        countOperand(n.toString());
    }

    @Override
    public void visit(CharLiteralExpr n, Void arg) {
        countOperand(n.toString());
    }

    @Override
    public void visit(IntegerLiteralExpr n, Void arg) {
        countOperand(n.toString());
    }

    @Override
    public void visit(DoubleLiteralExpr n, Void arg) {
        countOperand(n.toString());
    }

    @Override
    public void visit(LongLiteralExpr n, Void arg) {
        countOperand(n.toString());
    }

    @Override
    public void visit(StringLiteralExpr n, Void arg) {
        countOperand(n.toString());
    }

    @Override
    public void visit(NullLiteralExpr n, Void arg) {
        countOperand(n.toString());
    }

    @Override
    public void visit(ArrayAccessExpr n, Void arg) {
        Expression nameExpr = n.getName();
        if (nameExpr instanceof NameExpr) {
            countOperand(((NameExpr) nameExpr).getNameAsString());
        } else if (nameExpr instanceof ArrayAccessExpr) {
            visit((ArrayAccessExpr) nameExpr, arg);
        } else {
            nameExpr.accept(this, arg);
        }
        n.getIndex().accept(this, arg);
    }

    @Override
    public void visit(NameExpr n, Void arg) {
        countOperand(n.getNameAsString());
    }

    @Override
    public void visit(VariableDeclarator n, Void arg) {
        if (n.getInitializer().isPresent()) {
            countOperand(n.getNameAsString());
        }
        super.visit(n, arg);
    }

    @Override
    public void visit(FieldAccessExpr n, Void arg) {
        countOperand(n.getNameAsString());
        Expression scope = n.getScope();
        if (scope instanceof NameExpr) {
            countOperand(((NameExpr) scope).getNameAsString());
        } else {
            scope.accept(this, arg);
        }
    }
}
