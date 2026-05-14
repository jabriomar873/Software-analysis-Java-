# Readability Analysis Plan

## Objective
Implement all feature metrics, data preprocessing, and classification logic so the full preprocess/classify pipeline passes unit, functional, and coverage requirements.

## Step-by-Step To-Do List
1. Scan the project for TODOs and confirm all unimplemented methods and their signatures in features, visitors, preprocess, and classify utilities.
2. Review Parser and utilities to confirm how snippets are parsed and how token ranges are retrieved.
3. Inspect OperatorType and any enums/constants used by visitors to align operator categories with expectations.
4. Check resources/truth_scores.csv to confirm column structure and how average rating is computed for Truth.
5. Implement NumberLinesFeature.computeMetric to count all lines in the raw snippet, including empty and comment lines, and handle trailing newlines consistently.
6. Implement TokenEntropyFeature.computeMetric by parsing the snippet, collecting token occurrences from the token range, and computing Shannon entropy with base-2 log; return 0 if no tokens exist.
7. Implement OperatorVisitor to count all operators required by the assignment: assignment, binary, unary, conditional, and type comparison operators.
8. Implement OperandVisitor to count operands required by the assignment: literals, variable names, field accesses, array accesses, and class names used in static method calls; count a declared variable only when it has an initializer.
9. Implement HalsteadVolumeFeature.computeMetric by using OperatorVisitor and OperandVisitor to obtain N1, N2, n1, n2, then compute N, n, and V = N * log2(n); guard against n = 0.
10. Implement CyclomaticComplexityVisitor to count branching constructs: if, for, foreach, while, do-while, catch clauses, conditional (?:), and short-circuit && and ||; include switch case labels but exclude default.
11. Implement CyclomaticComplexityFeature.computeMetric to translate the visitor counts into the expected complexity value and confirm whether the base complexity is 0 or 1 using tests.
12. Implement Preprocess.collectCSVBody to load truth scores, compute average rating per snippet, derive Y/N via TRUTH_THRESHOLD, and output CSV rows ordered by filename (1.jsnp, 2.jsnp, ...), with feature values rounded to 2 decimals.
13. Implement Classify.loadDataset to read the CSV into Weka Instances and set the class attribute to the last column regardless of its name.
14. Implement Classify.trainAndEvaluate to train a Weka Logistic classifier and evaluate with 10-fold cross-validation using seed 1.
15. Add unit tests for each feature class and each visitor, ensuring all test class names end with Test and live in the correct test package.
16. Add functional tests for preprocess output ordering/format and classify behavior, plus one end-to-end pipeline test.
17. Ensure compliance with assignment rules for LLM usage by storing prompts and responses under the LLM folder and annotating any LLM-assisted code.
18. Run mvn test and fix failures until all unit and functional tests pass.
19. Run mvn clean test pitest:mutationCoverage and review target/pit-reports for coverage and mutation score compliance.
20. Do a final check of CSV formatting (decimal separator, column order, class label last) and CLI usage before submission.

## Expected Outputs
- Feature metrics implemented and returning correct values.
- Preprocess generates a properly ordered CSV with required columns.
- Classify trains and evaluates logistic regression using Weka with 10-fold CV (seed 1).
- Unit and functional tests passing with required coverage and mutation thresholds.
