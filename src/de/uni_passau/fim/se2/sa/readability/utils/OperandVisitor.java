package de.uni_passau.fim.se2.sa.readability.utils;

import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.ArrayAccessExpr;
import com.github.javaparser.ast.expr.BooleanLiteralExpr;
import com.github.javaparser.ast.expr.CharLiteralExpr;
import com.github.javaparser.ast.expr.DoubleLiteralExpr;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.FieldAccessExpr;
import com.github.javaparser.ast.expr.IntegerLiteralExpr;
import com.github.javaparser.ast.expr.LongLiteralExpr;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.expr.NullLiteralExpr;
import com.github.javaparser.ast.expr.StringLiteralExpr;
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

    private void addOperand(String operand) {
        // LLM-assisted: see LLM/implementation_log.md
        operandsPerMethod.merge(operand, 1, Integer::sum);
    }

    @Override
    public void visit(BooleanLiteralExpr n, Void arg) {
        // LLM-assisted: see LLM/implementation_log.md
        addOperand(n.toString());
        super.visit(n, arg);
    }

    @Override
    public void visit(CharLiteralExpr n, Void arg) {
        // LLM-assisted: see LLM/implementation_log.md
        addOperand(n.toString());
        super.visit(n, arg);
    }

    @Override
    public void visit(IntegerLiteralExpr n, Void arg) {
        // LLM-assisted: see LLM/implementation_log.md
        addOperand(n.toString());
        super.visit(n, arg);
    }

    @Override
    public void visit(DoubleLiteralExpr n, Void arg) {
        // LLM-assisted: see LLM/implementation_log.md
        addOperand(n.toString());
        super.visit(n, arg);
    }

    @Override
    public void visit(LongLiteralExpr n, Void arg) {
        // LLM-assisted: see LLM/implementation_log.md
        addOperand(n.toString());
        super.visit(n, arg);
    }

    @Override
    public void visit(StringLiteralExpr n, Void arg) {
        // LLM-assisted: see LLM/implementation_log.md
        addOperand(n.toString());
        super.visit(n, arg);
    }

    @Override
    public void visit(NullLiteralExpr n, Void arg) {
        // LLM-assisted: see LLM/implementation_log.md
        addOperand(n.toString());
        super.visit(n, arg);
    }

    @Override
    public void visit(NameExpr n, Void arg) {
        // LLM-assisted: see LLM/implementation_log.md
        addOperand(n.getNameAsString());
        super.visit(n, arg);
    }

    @Override
    public void visit(VariableDeclarator n, Void arg) {
        // LLM-assisted: see LLM/implementation_log.md
        if (n.getInitializer().isPresent()) {
            addOperand(n.getNameAsString());
        }
        super.visit(n, arg);
    }

    @Override
    public void visit(FieldAccessExpr n, Void arg) {
        // LLM-assisted: see LLM/implementation_log.md
        addOperand(n.getNameAsString());
        Expression scope = n.getScope();
        if (scope.isNameExpr()) {
            addOperand(scope.asNameExpr().getNameAsString());
        } else {
            scope.accept(this, arg);
        }
    }

    @Override
    public void visit(ArrayAccessExpr n, Void arg) {
        // LLM-assisted: see LLM/implementation_log.md
        Expression nameExpr = n.getName();
        if (nameExpr.isNameExpr()) {
            addOperand(nameExpr.asNameExpr().getNameAsString());
        } else {
            nameExpr.accept(this, arg);
        }
        n.getIndex().accept(this, arg);
    }
}
