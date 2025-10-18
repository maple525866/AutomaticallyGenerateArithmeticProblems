package com.code;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 数字表达式测试类
 * 测试NumberExpression的各种功能
 */
public class NumberExpressionTest {

    @Test
    @DisplayName("测试使用Fraction创建数字表达式")
    public void testCreateWithFraction() {
        Fraction fraction = new Fraction(5);
        NumberExpression expr = new NumberExpression(fraction);
        
        assertEquals(fraction, expr.evaluate());
        assertEquals("5", expr.toString());
        assertEquals(0, expr.getOperatorCount());
    }

    @Test
    @DisplayName("测试使用整数创建数字表达式")
    public void testCreateWithInteger() {
        NumberExpression expr = new NumberExpression(7);
        
        assertEquals(new Fraction(7), expr.evaluate());
        assertEquals("7", expr.toString());
        assertEquals(0, expr.getOperatorCount());
    }

    @Test
    @DisplayName("测试使用真分数创建数字表达式")
    public void testCreateWithProperFraction() {
        NumberExpression expr = new NumberExpression(3, 4);
        
        assertEquals(new Fraction(3, 4), expr.evaluate());
        assertEquals("3/4", expr.toString());
        assertEquals(0, expr.getOperatorCount());
    }

    @Test
    @DisplayName("测试使用带分数创建数字表达式")
    public void testCreateWithMixedNumber() {
        NumberExpression expr = new NumberExpression(2, 3, 8);
        
        assertEquals(new Fraction(2, 3, 8), expr.evaluate());
        assertEquals("2'3/8", expr.toString());
        assertEquals(0, expr.getOperatorCount());
    }

    @Test
    @DisplayName("测试零值数字表达式")
    public void testZeroExpression() {
        NumberExpression expr = new NumberExpression(0);
        
        assertEquals(new Fraction(0), expr.evaluate());
        assertEquals("0", expr.toString());
    }

    @Test
    @DisplayName("测试分数自动化简")
    public void testFractionSimplification() {
        // 假分数应该自动转为带分数
        NumberExpression expr1 = new NumberExpression(7, 3);
        assertEquals("2'1/3", expr1.toString());
        
        // 可约分的分数应该自动约分
        NumberExpression expr2 = new NumberExpression(6, 8);
        assertEquals("3/4", expr2.toString());
        
        // 分子为0的分数应该变为整数0
        NumberExpression expr3 = new NumberExpression(0, 5);
        assertEquals("0", expr3.toString());
    }

    @Test
    @DisplayName("测试表达式克隆")
    public void testExpressionClone() {
        NumberExpression original = new NumberExpression(new Fraction(2, 3, 5));
        NumberExpression cloned = (NumberExpression) original.clone();
        
        // 验证克隆的正确性
        assertEquals(original.evaluate(), cloned.evaluate());
        assertEquals(original.toString(), cloned.toString());
        assertEquals(original.getOperatorCount(), cloned.getOperatorCount());
        assertEquals(original.getCanonicalForm(), cloned.getCanonicalForm());
        
        // 确保是不同的对象
        assertNotSame(original, cloned);
    }

    @Test
    @DisplayName("测试规范化形式")
    public void testCanonicalForm() {
        NumberExpression expr1 = new NumberExpression(5);
        NumberExpression expr2 = new NumberExpression(new Fraction(5));
        
        // 相同值的表达式应该有相同的规范化形式
        assertEquals(expr1.getCanonicalForm(), expr2.getCanonicalForm());
        
        NumberExpression expr3 = new NumberExpression(3, 4);
        NumberExpression expr4 = new NumberExpression(6, 8); // 等价于3/4
        
        // 等价分数应该有相同的规范化形式
        assertEquals(expr3.getCanonicalForm(), expr4.getCanonicalForm());
    }

    @Test
    @DisplayName("测试表达式相等性")
    public void testEquality() {
        NumberExpression expr1 = new NumberExpression(5);
        NumberExpression expr2 = new NumberExpression(new Fraction(5));
        NumberExpression expr3 = new NumberExpression(3);
        
        // 相等的表达式
        assertEquals(expr1, expr2);
        assertEquals(expr1.hashCode(), expr2.hashCode());
        
        // 不相等的表达式
        assertNotEquals(expr1, expr3);
        assertNotEquals(expr1.hashCode(), expr3.hashCode());
        
        // 与自身相等
        assertEquals(expr1, expr1);
        
        // 与null不相等
        assertNotEquals(expr1, null);
        
        // 与不同类型不相等
        assertNotEquals(expr1, "5");
    }

    @Test
    @DisplayName("测试分数相等性")
    public void testFractionEquality() {
        NumberExpression expr1 = new NumberExpression(1, 2);
        NumberExpression expr2 = new NumberExpression(2, 4); // 等价于1/2
        NumberExpression expr3 = new NumberExpression(1, 3);
        
        assertEquals(expr1, expr2);
        assertNotEquals(expr1, expr3);
    }

    @Test
    @DisplayName("测试带分数相等性")
    public void testMixedNumberEquality() {
        NumberExpression expr1 = new NumberExpression(1, 1, 2); // 1'1/2
        NumberExpression expr2 = new NumberExpression(3, 2); // 3/2，等价于1'1/2
        NumberExpression expr3 = new NumberExpression(2, 1, 4); // 2'1/4
        
        assertEquals(expr1, expr2);
        assertNotEquals(expr1, expr3);
    }

    @Test
    @DisplayName("测试getValue方法")
    public void testGetValue() {
        Fraction originalFraction = new Fraction(2, 3, 5);
        NumberExpression expr = new NumberExpression(originalFraction);
        
        assertEquals(originalFraction, expr.getValue());
    }

    @Test
    @DisplayName("测试各种分数格式的字符串表示")
    public void testStringRepresentations() {
        // 自然数
        NumberExpression expr1 = new NumberExpression(5);
        assertEquals("5", expr1.toString());
        
        // 真分数
        NumberExpression expr2 = new NumberExpression(3, 7);
        assertEquals("3/7", expr2.toString());
        
        // 带分数
        NumberExpression expr3 = new NumberExpression(2, 5, 9);
        assertEquals("2'5/9", expr3.toString());
        
        // 零
        NumberExpression expr4 = new NumberExpression(0);
        assertEquals("0", expr4.toString());
        
        // 假分数转带分数
        NumberExpression expr5 = new NumberExpression(11, 4);
        assertEquals("2'3/4", expr5.toString());
    }

    @Test
    @DisplayName("测试大数值处理")
    public void testLargeNumbers() {
        NumberExpression expr1 = new NumberExpression(1000);
        assertEquals(new Fraction(1000), expr1.evaluate());
        assertEquals("1000", expr1.toString());
        
        NumberExpression expr2 = new NumberExpression(999, 1000);
        assertEquals(new Fraction(999, 1000), expr2.evaluate());
        assertEquals("999/1000", expr2.toString());
    }

    @Test
    @DisplayName("测试边界情况")
    public void testEdgeCases() {
        // 分子为1的真分数
        NumberExpression expr1 = new NumberExpression(1, 5);
        assertEquals("1/5", expr1.toString());
        
        // 分子比分母小1
        NumberExpression expr2 = new NumberExpression(4, 5);
        assertEquals("4/5", expr2.toString());
        
        // 整数部分为1的带分数
        NumberExpression expr3 = new NumberExpression(1, 1, 3);
        assertEquals("1'1/3", expr3.toString());
    }

    @Test
    @DisplayName("测试无效输入的处理")
    public void testInvalidInputHandling() {
        // 分母为0应该抛出异常
        assertThrows(IllegalArgumentException.class, () -> new NumberExpression(1, 0));
        assertThrows(IllegalArgumentException.class, () -> new NumberExpression(2, 3, 0));
    }

    @Test
    @DisplayName("测试计算稳定性")
    public void testCalculationStability() {
        NumberExpression expr = new NumberExpression(2, 3, 7);
        
        // 多次计算应该得到相同结果
        Fraction result1 = expr.evaluate();
        Fraction result2 = expr.evaluate();
        Fraction result3 = expr.evaluate();
        
        assertEquals(result1, result2);
        assertEquals(result2, result3);
    }

    @Test
    @DisplayName("测试toString方法的一致性")
    public void testToStringConsistency() {
        NumberExpression expr = new NumberExpression(3, 2, 5);
        
        // toString方法多次调用应该返回相同结果
        String str1 = expr.toString();
        String str2 = expr.toString();
        String str3 = expr.toString();
        
        assertEquals(str1, str2);
        assertEquals(str2, str3);
    }
}
