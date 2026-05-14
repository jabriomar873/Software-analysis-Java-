package de.uni_passau.fim.se2.sa.readability.features;

import com.github.javaparser.ParseException;
import com.github.javaparser.ast.body.BodyDeclaration;
import de.uni_passau.fim.se2.sa.readability.utils.OperandVisitor;
import de.uni_passau.fim.se2.sa.readability.utils.OperatorVisitor;
import de.uni_passau.fim.se2.sa.readability.utils.Parser;

import java.util.Map;

public class HalsteadVolumeFeature extends FeatureMetric {

    /**
     * Computes the Halstead Volume metric based on the given code snippet.
     *
     * @return Halstead Volume of the given code snippet.
     */
    @Override
    public double computeMetric(String codeSnippet) {
        if (codeSnippet == null || codeSnippet.isEmpty()) {
            return 0.0;
        }
        try {
            BodyDeclaration<?> ast = Parser.parseJavaSnippet(codeSnippet);
            OperatorVisitor operatorVisitor = new OperatorVisitor();
            OperandVisitor operandVisitor = new OperandVisitor();
            ast.accept(operatorVisitor, null);
            ast.accept(operandVisitor, null);

            Map<OperatorVisitor.OperatorType, Integer> operators = operatorVisitor.getOperatorsPerMethod();
            Map<String, Integer> operands = operandVisitor.getOperandsPerMethod();

            int N1 = operators.values().stream().mapToInt(Integer::intValue).sum();
            int N2 = operands.values().stream().mapToInt(Integer::intValue).sum();
            int n1 = operators.size();
            int n2 = operands.size();

            int N = N1 + N2;
            int n = n1 + n2;

            if (n == 0 || N == 0) {
                return 0.0;
            }

            return N * (Math.log(n) / Math.log(2));
        } catch (ParseException e) {
            return 0.0;
        }
    }

    @Override
    public String getIdentifier() {
        return "HalsteadVolume";
    }
}
