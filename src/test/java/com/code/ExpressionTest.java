package com.code;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 表达式测试类
 * 测试表达式的基本功能和计算
 */
public class ExpressionTest {

    @Test
    @DisplayName("测试数字表达式的创建和计算")
    public void testNumberExpression() {
        Expression expr = new NumberExpression(new Fraction(5));
        assertEquals(new Fraction(5), expr.evaluate());
        assertEquals("5", expr.toString());
        assertEquals(0, expr.getOperatorCount());
    }

    @Test
    @DisplayName("测试简单加法表达式")
    public void testSimpleAddition() {
        Expression left = new NumberExpression(new Fraction(2));
        Expression right = new NumberExpression(new Fraction(3));
        Expression expr = new BinaryExpression(left, Operator.ADD, right);
        
        assertEquals(new Fraction(5), expr.evaluate());
        assertEquals("2 + 3", expr.toString());
        assertEquals(1, expr.getOperatorCount());
    }

    @Test
    @DisplayName("测试分数加法表达式")
    public void testFractionAddition() {
        Expression left = new NumberExpression(new Fraction(1, 2));
        Expression right = new NumberExpression(new Fraction(1, 3));
        Expression expr = new BinaryExpression(left, Operator.ADD, right);
        
        Fraction expected = new Fraction(5, 6);
        assertEquals(expected, expr.evaluate());
        assertEquals("1/2 + 1/3", expr.toString());
    }

    @Test
    @DisplayName("测试减法表达式")
    public void testSubtraction() {
        Expression left = new NumberExpression(new Fraction(5));
        Expression right = new NumberExpression(new Fraction(2));
        Expression expr = new BinaryExpression(left, Operator.SUBTRACT, right);
        
        assertEquals(new Fraction(3), expr.evaluate());
        assertEquals("5 - 2", expr.toString());
    }

    @Test
    @DisplayName("测试乘法表达式")
    public void testMultiplication() {
        Expression left = new NumberExpression(new Fraction(2, 3));
        Expression right = new NumberExpression(new Fraction(3, 4));
        Expression expr = new BinaryExpression(left, Operator.MULTIPLY, right);
        
        Fraction expected = new Fraction(1, 2);
        assertEquals(expected, expr.evaluate());
        assertEquals("2/3 × 3/4", expr.toString());
    }

    @Test
    @DisplayName("测试除法表达式")
    public void testDivision() {
        Expression left = new NumberExpression(new Fraction(1, 2));
        Expression right = new NumberExpression(new Fraction(1, 4));
        Expression expr = new BinaryExpression(left, Operator.DIVIDE, right);
        
        assertEquals(new Fraction(2), expr.evaluate());
        assertEquals("1/2 ÷ 1/4", expr.toString());
    }

    @Test
    @DisplayName("测试嵌套表达式")
    public void testNestedExpression() {
        // (2 + 3) × 4
        Expression inner = new BinaryExpression(
            new NumberExpression(new Fraction(2)),
            Operator.ADD,
            new NumberExpression(new Fraction(3))
        );
        Expression outer = new BinaryExpression(
            inner,
            Operator.MULTIPLY,
            new NumberExpression(new Fraction(4))
        );
        
        assertEquals(new Fraction(20), outer.evaluate());
        assertEquals("(2 + 3) × 4", outer.toString());
        assertEquals(2, outer.getOperatorCount());
    }

    @Test
    @DisplayName("测试运算符优先级的括号处理")
    public void testOperatorPrecedence() {
        // 2 + 3 × 4 (应该显示为 2 + 3 × 4，不需要括号)
        Expression mult = new BinaryExpression(
            new NumberExpression(new Fraction(3)),
            Operator.MULTIPLY,
            new NumberExpression(new Fraction(4))
        );
        Expression expr = new BinaryExpression(
            new NumberExpression(new Fraction(2)),
            Operator.ADD,
            mult
        );
        
        assertEquals("2 + 3 × 4", expr.toString());
        assertEquals(new Fraction(14), expr.evaluate());
        
        // (2 + 3) × 4 (需要括号)
        Expression add = new BinaryExpression(
            new NumberExpression(new Fraction(2)),
            Operator.ADD,
            new NumberExpression(new Fraction(3))
        );
        Expression expr2 = new BinaryExpression(
            add,
            Operator.MULTIPLY,
            new NumberExpression(new Fraction(4))
        );
        
        assertEquals("(2 + 3) × 4", expr2.toString());
        assertEquals(new Fraction(20), expr2.evaluate());
    }

    @Test
    @DisplayName("测试表达式克隆")
    public void testExpressionClone() {
        Expression original = new BinaryExpression(
            new NumberExpression(new Fraction(2)),
            Operator.ADD,
            new NumberExpression(new Fraction(3))
        );
        
        Expression cloned = original.clone();
        
        assertEquals(original.evaluate(), cloned.evaluate());
        assertEquals(original.toString(), cloned.toString());
        assertEquals(original.getOperatorCount(), cloned.getOperatorCount());
        
        // 确保是深拷贝，而不是同一个对象
        assertNotSame(original, cloned);
    }

    @Test
    @DisplayName("测试规范化形式")
    public void testCanonicalForm() {
        // 交换律：2 + 3 和 3 + 2 应该有相同的规范形式
        Expression expr1 = new BinaryExpression(
            new NumberExpression(new Fraction(2)),
            Operator.ADD,
            new NumberExpression(new Fraction(3))
        );
        Expression expr2 = new BinaryExpression(
            new NumberExpression(new Fraction(3)),
            Operator.ADD,
            new NumberExpression(new Fraction(2))
        );
        
        assertEquals(expr1.getCanonicalForm(), expr2.getCanonicalForm());
        
        // 不满足交换律的运算应该有不同的规范形式
        Expression expr3 = new BinaryExpression(
            new NumberExpression(new Fraction(3)),
            Operator.SUBTRACT,
            new NumberExpression(new Fraction(2))
        );
        Expression expr4 = new BinaryExpression(
            new NumberExpression(new Fraction(2)),
            Operator.SUBTRACT,
            new NumberExpression(new Fraction(3))
        );
        
        assertNotEquals(expr3.getCanonicalForm(), expr4.getCanonicalForm());
    }

    @Test
    @DisplayName("测试复杂表达式的计算")
    public void testComplexExpression() {
        // 1/2 + 2/3 - 1/6 = 1
        Expression expr1 = new BinaryExpression(
            new NumberExpression(new Fraction(1, 2)),
            Operator.ADD,
            new NumberExpression(new Fraction(2, 3))
        );
        Expression expr2 = new BinaryExpression(
            expr1,
            Operator.SUBTRACT,
            new NumberExpression(new Fraction(1, 6))
        );
        
        assertEquals(new Fraction(1), expr2.evaluate());
        assertEquals(2, expr2.getOperatorCount());
    }
}
