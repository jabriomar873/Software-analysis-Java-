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
        // Implement the Halstead Volume metric using the OperandVisitor and OperatorVisitor.
        // LLM-assisted: see LLM/implementation_log.md
        if (codeSnippet == null || codeSnippet.isEmpty()) {
            return 0.0;
        }
        try {
            BodyDeclaration<?> parsedSnippet = Parser.parseJavaSnippet(codeSnippet);
            OperatorVisitor operatorVisitor = new OperatorVisitor();
            OperandVisitor operandVisitor = new OperandVisitor();

            parsedSnippet.accept(operatorVisitor, null);
            parsedSnippet.accept(operandVisitor, null);

            Map<OperatorVisitor.OperatorType, Integer> operators = operatorVisitor.getOperatorsPerMethod();
            Map<String, Integer> operands = operandVisitor.getOperandsPerMethod();

            int totalOperators = 0;
            for (int count : operators.values()) {
                totalOperators += count;
            }

            int totalOperands = 0;
            for (int count : operands.values()) {
                totalOperands += count;
            }

            int uniqueOperators = operators.size();
            int uniqueOperands = operands.size();
            int programLength = totalOperators + totalOperands;
            int programVocabulary = uniqueOperators + uniqueOperands;

            if (programLength == 0 || programVocabulary == 0) {
                return 0.0;
            }

            double log2Vocabulary = Math.log(programVocabulary) / Math.log(2);
            return programLength * log2Vocabulary;
        } catch (ParseException e) {
            return 0.0;
        }
    }

    @Override
    public String getIdentifier() {
        return "HalsteadVolume";
    }
}
