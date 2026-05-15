package de.uni_passau.fim.se2.sa.readability.utils;

import com.github.javaparser.ast.expr.BinaryExpr;
import com.github.javaparser.ast.expr.ConditionalExpr;
import com.github.javaparser.ast.stmt.CatchClause;
import com.github.javaparser.ast.stmt.DoStmt;
import com.github.javaparser.ast.stmt.ForEachStmt;
import com.github.javaparser.ast.stmt.ForStmt;
import com.github.javaparser.ast.stmt.IfStmt;
import com.github.javaparser.ast.stmt.SwitchEntry;
import com.github.javaparser.ast.stmt.WhileStmt;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;

public class CyclomaticComplexityVisitor extends VoidVisitorAdapter<Void> {

    private int complexity;

    public CyclomaticComplexityVisitor() {
        // LLM-assisted: see LLM/implementation_log.md
        this.complexity = 1;
    }

    public int getComplexity() {
        return complexity;
    }

    @Override
    public void visit(IfStmt n, Void arg) {
        // LLM-assisted: see LLM/implementation_log.md
        complexity++;
        super.visit(n, arg);
    }

    @Override
    public void visit(ForStmt n, Void arg) {
        // LLM-assisted: see LLM/implementation_log.md
        complexity++;
        super.visit(n, arg);
    }

    @Override
    public void visit(ForEachStmt n, Void arg) {
        // LLM-assisted: see LLM/implementation_log.md
        complexity++;
        super.visit(n, arg);
    }

    @Override
    public void visit(WhileStmt n, Void arg) {
        // LLM-assisted: see LLM/implementation_log.md
        complexity++;
        super.visit(n, arg);
    }

    @Override
    public void visit(DoStmt n, Void arg) {
        // LLM-assisted: see LLM/implementation_log.md
        complexity++;
        super.visit(n, arg);
    }

    @Override
    public void visit(CatchClause n, Void arg) {
        // LLM-assisted: see LLM/implementation_log.md
        complexity++;
        super.visit(n, arg);
    }

    @Override
    public void visit(ConditionalExpr n, Void arg) {
        // LLM-assisted: see LLM/implementation_log.md
        complexity++;
        super.visit(n, arg);
    }

    @Override
    public void visit(SwitchEntry n, Void arg) {
        // LLM-assisted: see LLM/implementation_log.md
        if (!n.getLabels().isEmpty()) {
            complexity += n.getLabels().size();
        }
        super.visit(n, arg);
    }

    @Override
    public void visit(BinaryExpr n, Void arg) {
        // LLM-assisted: see LLM/implementation_log.md
        if (n.getOperator() == BinaryExpr.Operator.AND || n.getOperator() == BinaryExpr.Operator.OR) {
            complexity++;
        }
        super.visit(n, arg);
    }

}