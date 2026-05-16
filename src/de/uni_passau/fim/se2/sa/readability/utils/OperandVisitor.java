package de.uni_passau.fim.se2.sa.readability.utils;

import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.ArrayAccessExpr;
import com.github.javaparser.ast.expr.BooleanLiteralExpr;
import com.github.javaparser.ast.expr.CharLiteralExpr;
import com.github.javaparser.ast.expr.DoubleLiteralExpr;
import com.github.javaparser.ast.expr.FieldAccessExpr;
import com.github.javaparser.ast.expr.IntegerLiteralExpr;
import com.github.javaparser.ast.expr.LongLiteralExpr;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.expr.NullLiteralExpr;
import com.github.javaparser.ast.expr.StringLiteralExpr;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class OperandVisitor extends VoidVisitorAdapter<Void> {

    private final Map<String, Integer> operandsPerMethod;
    private final Set<String> arrayAccessNames = new HashSet<>();

    public OperandVisitor() {
        operandsPerMethod = new HashMap<>();
    }

    public Map<String, Integer> getOperandsPerMethod() {
        return operandsPerMethod;
    }

    @Override
    public void visit(BooleanLiteralExpr n, Void arg) {
        operandsPerMethod.merge(String.valueOf(n.getValue()), 1, Integer::sum);
        super.visit(n, arg);
    }

    @Override
    public void visit(CharLiteralExpr n, Void arg) {
        operandsPerMethod.merge(n.getValue(), 1, Integer::sum);
        super.visit(n, arg);
    }

    @Override
    public void visit(IntegerLiteralExpr n, Void arg) {
        operandsPerMethod.merge(n.getValue(), 1, Integer::sum);
        super.visit(n, arg);
    }

    @Override
    public void visit(DoubleLiteralExpr n, Void arg) {
        operandsPerMethod.merge(n.getValue(), 1, Integer::sum);
        super.visit(n, arg);
    }

    @Override
    public void visit(LongLiteralExpr n, Void arg) {
        operandsPerMethod.merge(n.getValue(), 1, Integer::sum);
        super.visit(n, arg);
    }

    @Override
    public void visit(StringLiteralExpr n, Void arg) {
        operandsPerMethod.merge(n.asString(), 1, Integer::sum);
        super.visit(n, arg);
    }

    @Override
    public void visit(NullLiteralExpr n, Void arg) {
        operandsPerMethod.merge("null", 1, Integer::sum);
        super.visit(n, arg);
    }

    @Override
    public void visit(ArrayAccessExpr n, Void arg) {
        if (n.getName() instanceof NameExpr) {
            arrayAccessNames.add(((NameExpr) n.getName()).getNameAsString());
        }
        n.getIndex().accept(this, arg);
    }

    @Override
    public void visit(NameExpr n, Void arg) {
        if (!arrayAccessNames.contains(n.getNameAsString())) {
            operandsPerMethod.merge(n.getNameAsString(), 1, Integer::sum);
        }
        super.visit(n, arg);
    }

    @Override
    public void visit(VariableDeclarator n, Void arg) {
        if (n.getInitializer().isPresent()) {
            operandsPerMethod.merge(n.getNameAsString(), 1, Integer::sum);
        }
        super.visit(n, arg);
    }

    @Override
    public void visit(FieldAccessExpr n, Void arg) {
        operandsPerMethod.merge(n.getNameAsString(), 1, Integer::sum);
        n.getScope().accept(this, arg);
    }
}
