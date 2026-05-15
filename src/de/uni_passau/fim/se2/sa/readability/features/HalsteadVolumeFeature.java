package de.uni_passau.fim.se2.sa.readability.features;

import com.github.javaparser.ast.body.BodyDeclaration;
import de.uni_passau.fim.se2.sa.readability.utils.OperandVisitor;
import de.uni_passau.fim.se2.sa.readability.utils.OperatorVisitor;
import de.uni_passau.fim.se2.sa.readability.utils.Parser;

import java.util.Map;

public class HalsteadVolumeFeature extends FeatureMetric {

    @Override
    public double computeMetric(String codeSnippet) {
        if (codeSnippet == null || codeSnippet.isEmpty()) {
            return 0.0;
        }
        try {
            BodyDeclaration<?> body = Parser.parseJavaSnippet(codeSnippet);
            OperatorVisitor operatorVisitor = new OperatorVisitor();
            OperandVisitor operandVisitor = new OperandVisitor();
            body.accept(operatorVisitor, null);
            body.accept(operandVisitor, null);

            int N1 = 0;
            for (int count : operatorVisitor.getOperatorsPerMethod().values()) {
                N1 += count;
            }
            int N2 = 0;
            for (int count : operandVisitor.getOperandsPerMethod().values()) {
                N2 += count;
            }
            int n1 = operatorVisitor.getOperatorsPerMethod().size();
            int n2 = operandVisitor.getOperandsPerMethod().size();

            int N = N1 + N2;
            int n = n1 + n2;

            if (N == 0 || n == 0) {
                return 0.0;
            }

            return N * (Math.log(n) / Math.log(2));
        } catch (Exception e) {
            return 0.0;
        }
    }

    @Override
    public String getIdentifier() {
        return "HalsteadVolume";
    }
}
