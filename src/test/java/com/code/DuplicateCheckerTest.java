package com.code;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

/**
 * 重复检测器测试类
 * 测试重复检测机制的各种情况
 */
public class DuplicateCheckerTest {

    private DuplicateChecker checker;

    @BeforeEach
    public void setUp() {
        checker = new DuplicateChecker();
    }

    @Test
    @DisplayName("测试基本重复检测")
    public void testBasicDuplicateDetection() {
        Expression expr1 = new BinaryExpression(
            new NumberExpression(new Fraction(2)),
            Operator.ADD,
            new NumberExpression(new Fraction(3))
        );

        // 第一次添加应该成功
        assertTrue(checker.addExpression(expr1));
        assertFalse(checker.isDuplicate(expr1));
        assertEquals(1, checker.size());

        // 第二次添加相同表达式应该失败
        assertFalse(checker.addExpression(expr1));
        assertTrue(checker.isDuplicate(expr1));
        assertEquals(1, checker.size());
    }

    @Test
    @DisplayName("测试交换律重复检测")
    public void testCommutativeDuplicateDetection() {
        // 2 + 3
        Expression expr1 = new BinaryExpression(
            new NumberExpression(new Fraction(2)),
            Operator.ADD,
            new NumberExpression(new Fraction(3))
        );

        // 3 + 2 (应该被认为是重复的)
        Expression expr2 = new BinaryExpression(
            new NumberExpression(new Fraction(3)),
            Operator.ADD,
            new NumberExpression(new Fraction(2))
        );

        assertTrue(checker.addExpression(expr1));
        assertTrue(checker.isDuplicate(expr2)); // 应该被检测为重复
        assertFalse(checker.addExpression(expr2)); // 添加应该失败
        assertEquals(1, checker.size());

        // 验证静态方法
        assertTrue(DuplicateChecker.areEquivalent(expr1, expr2));
    }

    @Test
    @DisplayName("测试乘法交换律重复检测")
    public void testMultiplicationCommutativeDuplicateDetection() {
        // 4 × 5
        Expression expr1 = new BinaryExpression(
            new NumberExpression(new Fraction(4)),
            Operator.MULTIPLY,
            new NumberExpression(new Fraction(5))
        );

        // 5 × 4 (应该被认为是重复的)
        Expression expr2 = new BinaryExpression(
            new NumberExpression(new Fraction(5)),
            Operator.MULTIPLY,
            new NumberExpression(new Fraction(4))
        );

        assertTrue(checker.addExpression(expr1));
        assertTrue(checker.isDuplicate(expr2));
        assertFalse(checker.addExpression(expr2));
        assertEquals(1, checker.size());
    }

    @Test
    @DisplayName("测试非交换律运算不被误判为重复")
    public void testNonCommutativeOperationsNotDuplicated() {
        // 5 - 3
        Expression expr1 = new BinaryExpression(
            new NumberExpression(new Fraction(5)),
            Operator.SUBTRACT,
            new NumberExpression(new Fraction(3))
        );

        // 3 - 5 (不应该被认为是重复的)
        Expression expr2 = new BinaryExpression(
            new NumberExpression(new Fraction(3)),
            Operator.SUBTRACT,
            new NumberExpression(new Fraction(5))
        );

        assertTrue(checker.addExpression(expr1));
        assertFalse(checker.isDuplicate(expr2)); // 不应该被检测为重复
        assertTrue(checker.addExpression(expr2)); // 添加应该成功
        assertEquals(2, checker.size());

        // 验证静态方法
        assertFalse(DuplicateChecker.areEquivalent(expr1, expr2));
    }

    @Test
    @DisplayName("测试除法非交换律")
    public void testDivisionNonCommutative() {
        // 6 ÷ 2
        Expression expr1 = new BinaryExpression(
            new NumberExpression(new Fraction(6)),
            Operator.DIVIDE,
            new NumberExpression(new Fraction(2))
        );

        // 2 ÷ 6 (不应该被认为是重复的)
        Expression expr2 = new BinaryExpression(
            new NumberExpression(new Fraction(2)),
            Operator.DIVIDE,
            new NumberExpression(new Fraction(6))
        );

        assertTrue(checker.addExpression(expr1));
        assertFalse(checker.isDuplicate(expr2));
        assertTrue(checker.addExpression(expr2));
        assertEquals(2, checker.size());
    }

    @Test
    @DisplayName("测试复杂表达式重复检测")
    public void testComplexExpressionDuplicateDetection() {
        // (2 + 3) × 4
        Expression inner1 = new BinaryExpression(
            new NumberExpression(new Fraction(2)),
            Operator.ADD,
            new NumberExpression(new Fraction(3))
        );
        Expression expr1 = new BinaryExpression(
            inner1,
            Operator.MULTIPLY,
            new NumberExpression(new Fraction(4))
        );

        // 4 × (3 + 2) (应该被认为是重复的，因为加法和乘法都满足交换律)
        Expression inner2 = new BinaryExpression(
            new NumberExpression(new Fraction(3)),
            Operator.ADD,
            new NumberExpression(new Fraction(2))
        );
        Expression expr2 = new BinaryExpression(
            new NumberExpression(new Fraction(4)),
            Operator.MULTIPLY,
            inner2
        );

        assertTrue(checker.addExpression(expr1));
        assertTrue(checker.isDuplicate(expr2));
        assertEquals(1, checker.size());
    }

    @Test
    @DisplayName("测试批量去重功能")
    public void testBatchDuplicateRemoval() {
        List<Expression> expressions = new ArrayList<>();
        
        // 添加一些表达式，包括重复的
        expressions.add(new BinaryExpression(
            new NumberExpression(new Fraction(2)),
            Operator.ADD,
            new NumberExpression(new Fraction(3))
        ));
        
        expressions.add(new BinaryExpression(
            new NumberExpression(new Fraction(3)),
            Operator.ADD,
            new NumberExpression(new Fraction(2))
        )); // 重复
        
        expressions.add(new BinaryExpression(
            new NumberExpression(new Fraction(4)),
            Operator.MULTIPLY,
            new NumberExpression(new Fraction(5))
        ));
        
        expressions.add(new BinaryExpression(
            new NumberExpression(new Fraction(5)),
            Operator.MULTIPLY,
            new NumberExpression(new Fraction(4))
        )); // 重复
        
        expressions.add(new BinaryExpression(
            new NumberExpression(new Fraction(6)),
            Operator.SUBTRACT,
            new NumberExpression(new Fraction(1))
        )); // 不重复

        List<Expression> unique = checker.removeDuplicates(expressions);
        
        assertEquals(3, unique.size()); // 应该只剩3个不重复的表达式
    }

    @Test
    @DisplayName("测试清空功能")
    public void testClearFunction() {
        Expression expr = new BinaryExpression(
            new NumberExpression(new Fraction(1)),
            Operator.ADD,
            new NumberExpression(new Fraction(2))
        );

        checker.addExpression(expr);
        assertEquals(1, checker.size());

        checker.clear();
        assertEquals(0, checker.size());
        
        // 清空后，之前的表达式应该可以重新添加
        assertTrue(checker.addExpression(expr));
        assertFalse(checker.isDuplicate(expr));
    }

    @Test
    @DisplayName("测试获取规范化形式")
    public void testGetCanonicalForms() {
        Expression expr1 = new BinaryExpression(
            new NumberExpression(new Fraction(1)),
            Operator.ADD,
            new NumberExpression(new Fraction(2))
        );
        
        Expression expr2 = new BinaryExpression(
            new NumberExpression(new Fraction(3)),
            Operator.MULTIPLY,
            new NumberExpression(new Fraction(4))
        );

        checker.addExpression(expr1);
        checker.addExpression(expr2);

        Set<String> canonicalForms = checker.getCanonicalForms();
        assertEquals(2, canonicalForms.size());
        
        // 验证包含正确的规范化形式
        assertTrue(canonicalForms.contains(expr1.getCanonicalForm()));
        assertTrue(canonicalForms.contains(expr2.getCanonicalForm()));
    }

    @Test
    @DisplayName("测试数字表达式重复检测")
    public void testNumberExpressionDuplicateDetection() {
        Expression expr1 = new NumberExpression(new Fraction(5));
        Expression expr2 = new NumberExpression(new Fraction(5));
        Expression expr3 = new NumberExpression(new Fraction(3));

        assertTrue(checker.addExpression(expr1));
        assertTrue(checker.isDuplicate(expr2)); // 相同的数字应该被检测为重复
        assertFalse(checker.addExpression(expr2));
        
        assertFalse(checker.isDuplicate(expr3)); // 不同的数字不应该被检测为重复
        assertTrue(checker.addExpression(expr3));
        
        assertEquals(2, checker.size());
    }

    @Test
    @DisplayName("测试混合运算符表达式")
    public void testMixedOperatorExpressions() {
        // 2 + 3 × 4 (加法和乘法混合)
        Expression mult = new BinaryExpression(
            new NumberExpression(new Fraction(3)),
            Operator.MULTIPLY,
            new NumberExpression(new Fraction(4))
        );
        Expression expr1 = new BinaryExpression(
            new NumberExpression(new Fraction(2)),
            Operator.ADD,
            mult
        );

        // 4 × 3 + 2 (由于乘法交换律，应该被认为是重复的)
        Expression mult2 = new BinaryExpression(
            new NumberExpression(new Fraction(4)),
            Operator.MULTIPLY,
            new NumberExpression(new Fraction(3))
        );
        Expression expr2 = new BinaryExpression(
            mult2,
            Operator.ADD,
            new NumberExpression(new Fraction(2))
        );

        assertTrue(checker.addExpression(expr1));
        assertTrue(checker.isDuplicate(expr2));
        assertEquals(1, checker.size());
    }
}
