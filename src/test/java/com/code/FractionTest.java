package com.code;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 分数类测试
 * 测试分数的基本运算、格式化、解析等功能
 */
public class FractionTest {

    @Test
    @DisplayName("测试自然数的创建和表示")
    public void testNaturalNumbers() {
        Fraction f = new Fraction(5);
        assertEquals("5", f.toString());
        assertTrue(f.isInteger());
        assertFalse(f.isProperFraction());
    }

    @Test
    @DisplayName("测试真分数的创建和表示")
    public void testProperFractions() {
        Fraction f = new Fraction(3, 5);
        assertEquals("3/5", f.toString());
        assertFalse(f.isInteger());
        assertTrue(f.isProperFraction());
    }

    @Test
    @DisplayName("测试带分数的创建和表示")
    public void testMixedNumbers() {
        Fraction f = new Fraction(2, 3, 8);
        assertEquals("2'3/8", f.toString());
        assertFalse(f.isInteger());
        assertFalse(f.isProperFraction());
    }

    @Test
    @DisplayName("测试分数的自动化简")
    public void testFractionSimplification() {
        // 假分数转为带分数
        Fraction f1 = new Fraction(7, 3);
        assertEquals("2'1/3", f1.toString());
        
        // 约分
        Fraction f2 = new Fraction(6, 8);
        assertEquals("3/4", f2.toString());
        
        // 分子为0
        Fraction f3 = new Fraction(0, 5);
        assertEquals("0", f3.toString());
    }

    @Test
    @DisplayName("测试分数加法运算")
    public void testAddition() {
        // 1/2 + 1/3 = 5/6
        Fraction f1 = new Fraction(1, 2);
        Fraction f2 = new Fraction(1, 3);
        Fraction result = f1.add(f2);
        assertEquals("5/6", result.toString());
        
        // 2'1/4 + 1'3/4 = 4
        Fraction f3 = new Fraction(2, 1, 4);
        Fraction f4 = new Fraction(1, 3, 4);
        Fraction result2 = f3.add(f4);
        assertEquals("4", result2.toString());
    }

    @Test
    @DisplayName("测试分数减法运算")
    public void testSubtraction() {
        // 5/6 - 1/3 = 1/2
        Fraction f1 = new Fraction(5, 6);
        Fraction f2 = new Fraction(1, 3);
        Fraction result = f1.subtract(f2);
        assertEquals("1/2", result.toString());
        
        // 3 - 1'1/2 = 1'1/2
        Fraction f3 = new Fraction(3);
        Fraction f4 = new Fraction(1, 1, 2);
        Fraction result2 = f3.subtract(f4);
        assertEquals("1'1/2", result2.toString());
    }

    @Test
    @DisplayName("测试分数乘法运算")
    public void testMultiplication() {
        // 2/3 × 3/4 = 1/2
        Fraction f1 = new Fraction(2, 3);
        Fraction f2 = new Fraction(3, 4);
        Fraction result = f1.multiply(f2);
        assertEquals("1/2", result.toString());
        
        // 2 × 1'1/2 = 3
        Fraction f3 = new Fraction(2);
        Fraction f4 = new Fraction(1, 1, 2);
        Fraction result2 = f3.multiply(f4);
        assertEquals("3", result2.toString());
    }

    @Test
    @DisplayName("测试分数除法运算")
    public void testDivision() {
        // 1/2 ÷ 1/4 = 2
        Fraction f1 = new Fraction(1, 2);
        Fraction f2 = new Fraction(1, 4);
        Fraction result = f1.divide(f2);
        assertEquals("2", result.toString());
        
        // 2 ÷ 4 = 1/2
        Fraction f3 = new Fraction(2);
        Fraction f4 = new Fraction(4);
        Fraction result2 = f3.divide(f4);
        assertEquals("1/2", result2.toString());
    }

    @Test
    @DisplayName("测试分数比较")
    public void testComparison() {
        Fraction f1 = new Fraction(1, 2);
        Fraction f2 = new Fraction(2, 4);
        Fraction f3 = new Fraction(3, 4);
        
        assertEquals(0, f1.compareTo(f2)); // 1/2 == 2/4
        assertTrue(f1.compareTo(f3) < 0);  // 1/2 < 3/4
        assertTrue(f3.compareTo(f1) > 0);  // 3/4 > 1/2
        assertTrue(f1.greaterThanOrEqual(f2)); // 1/2 >= 2/4
        assertTrue(f3.greaterThanOrEqual(f1)); // 3/4 >= 1/2
    }

    @Test
    @DisplayName("测试分数字符串解析")
    public void testParsing() {
        // 解析自然数
        Fraction f1 = Fraction.parse("5");
        assertEquals("5", f1.toString());
        
        // 解析真分数
        Fraction f2 = Fraction.parse("3/5");
        assertEquals("3/5", f2.toString());
        
        // 解析带分数
        Fraction f3 = Fraction.parse("2'3/8");
        assertEquals("2'3/8", f3.toString());
    }

    @Test
    @DisplayName("测试异常情况处理")
    public void testExceptionHandling() {
        // 分母为0
        assertThrows(IllegalArgumentException.class, () -> new Fraction(1, 0));
        
        // 除数为0
        Fraction f1 = new Fraction(1, 2);
        Fraction f2 = new Fraction(0);
        assertThrows(ArithmeticException.class, () -> f1.divide(f2));
        
        // 解析无效字符串
        assertThrows(NumberFormatException.class, () -> Fraction.parse("invalid"));
    }

    @Test
    @DisplayName("测试分数相等性和哈希码")
    public void testEqualsAndHashCode() {
        Fraction f1 = new Fraction(1, 2);
        Fraction f2 = new Fraction(2, 4);
        Fraction f3 = new Fraction(1, 3);
        
        assertEquals(f1, f2); // 1/2 == 2/4
        assertNotEquals(f1, f3); // 1/2 != 1/3
        assertEquals(f1.hashCode(), f2.hashCode());
        assertNotEquals(f1.hashCode(), f3.hashCode());
    }
}
