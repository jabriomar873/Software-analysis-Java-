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
        // LLM-assisted implementation.
        BodyDeclaration<?> bodyDeclaration;
        try {
            bodyDeclaration = Parser.parseJavaSnippet(codeSnippet);
        } catch (ParseException e) {
            throw new IllegalArgumentException("Could not parse code snippet", e);
        }

        OperatorVisitor operatorVisitor = new OperatorVisitor();
        OperandVisitor operandVisitor = new OperandVisitor();
        bodyDeclaration.accept(operatorVisitor, null);
        bodyDeclaration.accept(operandVisitor, null);

        Map<OperatorVisitor.OperatorType, Integer> operators = operatorVisitor.getOperatorsPerMethod();
        Map<String, Integer> operands = operandVisitor.getOperandsPerMethod();

        int totalOperators = operators.values().stream().mapToInt(Integer::intValue).sum();
        int totalOperands = operands.values().stream().mapToInt(Integer::intValue).sum();
        int uniqueOperators = operators.size();
        int uniqueOperands = operands.size();

        int programLength = totalOperators + totalOperands;
        int programVocabulary = uniqueOperators + uniqueOperands;

        if (programVocabulary == 0) {
            return 0;
        }

        return programLength * (Math.log(programVocabulary) / Math.log(2));
    }

    @Override
    public String getIdentifier() {
        return "HalsteadVolume";
    }
}
