package de.uni_passau.fim.se2.sa.readability.features;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CyclomaticComplexityFeatureTest {

    private final CyclomaticComplexityFeature feature = new CyclomaticComplexityFeature();

    @Test
    void testNullSnippetReturnsBaseComplexity() {
        assertEquals(1.0, feature.computeMetric(null));
    }

    @Test
    void testEmptySnippetReturnsBaseComplexity() {
        assertEquals(1.0, feature.computeMetric(""));
    }

    @Test
    void testEmptyMethodReturnsBaseComplexity() {
        assertEquals(1.0, feature.computeMetric("void m(){}"));
    }

    @Test
    void testMethodWithIfReturnsTwo() {
        assertEquals(2.0, feature.computeMetric("void m(){if(true){}}"));
    }

    @Test
    void testMethodWithIfElseReturnsTwo() {
        assertEquals(2.0, feature.computeMetric("void m(){if(true){}else{}}"));
    }

    @Test
    void testMethodWithForAndIfReturnsThree() {
        assertEquals(3.0, feature.computeMetric("void m(){for(int i=0;i<10;i++){if(i>5){}}}"));
    }

    @Test
    void testMethodWithTernaryReturnsTwo() {
        assertEquals(2.0, feature.computeMetric("int m(){return true?1:0;}"));
    }

    @Test
    void testMethodWithAndOperatorReturnsThree() {
        assertEquals(3.0, feature.computeMetric("void m(){if(true&&true){}}"));
    }

    @Test
    void testNestedTernary() {
        assertEquals(3.0, feature.computeMetric("int m(){int x=0;return x>0?(x>5?1:0):-1;}"));
    }

    @Test
    void testNestedAndOperator() {
        assertEquals(4.0, feature.computeMetric("void m(){boolean a=true,b=true,c=true;if(a&&b&&c){}}"));
    }

    @Test
    void testSwitchWithCases() {
        assertEquals(4.0, feature.computeMetric("void m(){int x=1;switch(x){case 1:break;case 2:break;case 3:break;default:break;}}"));
    }

    @Test
    void testInvalidSnippetReturnsBaseComplexity() {
        assertEquals(1.0, feature.computeMetric("not valid @@@"));
    }

    @Test
    void testGetIdentifier() {
        assertEquals("CyclomaticComplexity", feature.getIdentifier());
    }
}
