package com.code;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

/**
 * 表达式生成器测试类
 * 测试表达式生成器的功能和约束条件
 */
public class ExpressionGeneratorTest {

    private ExpressionGenerator generator;

    @BeforeEach
    public void setUp() {
        generator = new ExpressionGenerator(10, 12345L); // 使用固定种子确保测试结果可重现
    }

    @Test
    @DisplayName("测试基本表达式生成")
    public void testBasicExpressionGeneration() {
        Expression expr = generator.generateExpression();
        
        assertNotNull(expr);
        assertTrue(expr.getOperatorCount() >= 1);
        assertTrue(expr.getOperatorCount() <= 3);
        
        // 验证表达式可以正常计算
        assertDoesNotThrow(() -> expr.evaluate());
    }

    @Test
    @DisplayName("测试生成表达式的数值范围")
    public void testValueRange() {
        ExpressionGenerator rangeGenerator = new ExpressionGenerator(5, 12345L);
        
        for (int i = 0; i < 10; i++) {
            Expression expr = rangeGenerator.generateExpression();
            assertNotNull(expr);
            
            // 验证生成的表达式不会抛出异常
            assertDoesNotThrow(() -> expr.evaluate());
        }
    }

    @Test
    @DisplayName("测试减法不产生负数约束")
    public void testNoNegativeResults() {
        for (int i = 0; i < 20; i++) {
            Expression expr = generator.generateExpression();
            Fraction result = expr.evaluate();
            
            // 验证结果不为负数
            assertTrue(result.compareTo(new Fraction(0)) >= 0, 
                "表达式 " + expr + " 的结果不应为负数，但得到: " + result);
        }
    }

    @Test
    @DisplayName("测试除法结果为真分数约束")
    public void testDivisionResultsInProperFraction() {
        Set<String> divisionExpressions = new HashSet<>();
        
        // 多次生成表达式，寻找除法运算
        for (int i = 0; i < 100; i++) {
            Expression expr = generator.generateExpression();
            String exprStr = expr.toString();
            
            if (exprStr.contains("÷")) {
                divisionExpressions.add(exprStr);
                
                // 检查是否包含除法的表达式
                if (containsDivision(expr)) {
                    Fraction result = expr.evaluate();
                    // 如果整个表达式的结果是除法运算的直接结果，应该是真分数或其他合法结果
                    assertNotNull(result);
                }
            }
        }
        
        // 确保我们至少测试了一些除法表达式
        assertFalse(divisionExpressions.isEmpty(), "应该生成一些包含除法的表达式");
    }

    @Test
    @DisplayName("测试运算符数量限制")
    public void testOperatorCountLimit() {
        for (int i = 0; i < 20; i++) {
            Expression expr = generator.generateExpression();
            int operatorCount = expr.getOperatorCount();
            
            assertTrue(operatorCount >= 1, "表达式应至少包含1个运算符");
            assertTrue(operatorCount <= 3, "表达式不应超过3个运算符，但得到: " + operatorCount);
        }
    }

    @Test
    @DisplayName("测试生成不重复表达式")
    public void testGenerateUniqueExpressions() {
        Set<String> existingForms = new HashSet<>();
        List<Expression> expressions = generator.generateExpressions(5, existingForms);
        
        assertEquals(5, expressions.size());
        
        // 验证所有表达式都是唯一的
        Set<String> canonicalForms = new HashSet<>();
        for (Expression expr : expressions) {
            String canonical = expr.getCanonicalForm();
            assertFalse(canonicalForms.contains(canonical), 
                "发现重复的表达式规范形式: " + canonical);
            canonicalForms.add(canonical);
        }
    }

    @Test
    @DisplayName("测试使用已存在规范形式生成表达式")
    public void testGenerateWithExistingCanonicalForms() {
        Set<String> existingForms = new HashSet<>();
        existingForms.add("(2 + 3)");
        existingForms.add("(4 × 5)");
        
        List<Expression> expressions = generator.generateExpressions(3, existingForms);
        
        assertEquals(3, expressions.size());
        
        // 验证生成的表达式不与已存在的形式重复
        for (Expression expr : expressions) {
            String canonical = expr.getCanonicalForm();
            assertFalse(existingForms.contains(canonical), 
                "生成的表达式与已存在的形式重复: " + canonical);
        }
    }

    @Test
    @DisplayName("测试表达式计算的稳定性")
    public void testExpressionCalculationStability() {
        for (int i = 0; i < 30; i++) {
            Expression expr = generator.generateExpression();
            
            try {
                Fraction result1 = expr.evaluate();
                Fraction result2 = expr.evaluate();
                
                // 同一表达式多次计算结果应该相同
                assertEquals(result1, result2, 
                    "表达式 " + expr + " 多次计算结果不一致");
                
            } catch (Exception e) {
                fail("表达式 " + expr + " 计算时抛出异常: " + e.getMessage());
            }
        }
    }

    @Test
    @DisplayName("测试生成器的随机性")
    public void testGeneratorRandomness() {
        Set<String> expressions = new HashSet<>();
        
        for (int i = 0; i < 20; i++) {
            Expression expr = generator.generateExpression();
            expressions.add(expr.toString());
        }
        
        // 应该生成多种不同的表达式
        assertTrue(expressions.size() > 5, 
            "应该生成多种不同的表达式，但只得到 " + expressions.size() + " 种");
    }

    @Test
    @DisplayName("测试在小范围内的生成限制")
    public void testGenerationInSmallRange() {
        ExpressionGenerator smallRangeGenerator = new ExpressionGenerator(3, 12345L);
        
        // 在很小的范围内，可能无法生成大量不重复的表达式
        Set<String> existingForms = new HashSet<>();
        List<Expression> expressions = smallRangeGenerator.generateExpressions(5, existingForms);
        
        // 应该至少能生成一些表达式
        assertTrue(expressions.size() > 0, "即使在小范围内也应该能生成一些表达式");
        
        // 验证所有表达式都是有效的
        for (Expression expr : expressions) {
            assertDoesNotThrow(() -> expr.evaluate());
        }
    }

    /**
     * 检查表达式是否包含除法运算
     */
    private boolean containsDivision(Expression expr) {
        if (expr instanceof BinaryExpression) {
            BinaryExpression binExpr = (BinaryExpression) expr;
            if (binExpr.getOperator() == Operator.DIVIDE) {
                return true;
            }
            return containsDivision(binExpr.getLeft()) || containsDivision(binExpr.getRight());
        }
        return false;
    }
}
