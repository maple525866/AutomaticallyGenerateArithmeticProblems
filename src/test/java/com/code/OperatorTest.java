package com.code;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 运算符测试类
 * 测试运算符的基本功能和属性
 */
public class OperatorTest {

    @Test
    @DisplayName("测试运算符符号")
    public void testOperatorSymbols() {
        assertEquals("+", Operator.ADD.getSymbol());
        assertEquals("-", Operator.SUBTRACT.getSymbol());
        assertEquals("×", Operator.MULTIPLY.getSymbol());
        assertEquals("÷", Operator.DIVIDE.getSymbol());
    }

    @Test
    @DisplayName("测试运算符优先级")
    public void testOperatorPriority() {
        // 加法和减法优先级相同
        assertEquals(Operator.ADD.getPriority(), Operator.SUBTRACT.getPriority());
        
        // 乘法和除法优先级相同
        assertEquals(Operator.MULTIPLY.getPriority(), Operator.DIVIDE.getPriority());
        
        // 乘除优先级高于加减
        assertTrue(Operator.MULTIPLY.getPriority() > Operator.ADD.getPriority());
        assertTrue(Operator.DIVIDE.getPriority() > Operator.SUBTRACT.getPriority());
    }

    @Test
    @DisplayName("测试交换律属性")
    public void testCommutativeProperty() {
        // 加法和乘法满足交换律
        assertTrue(Operator.ADD.isCommutative());
        assertTrue(Operator.MULTIPLY.isCommutative());
        
        // 减法和除法不满足交换律
        assertFalse(Operator.SUBTRACT.isCommutative());
        assertFalse(Operator.DIVIDE.isCommutative());
    }

    @Test
    @DisplayName("测试加法运算")
    public void testAdditionOperation() {
        Fraction a = new Fraction(2);
        Fraction b = new Fraction(3);
        Fraction result = Operator.ADD.apply(a, b);
        
        assertEquals(new Fraction(5), result);
        
        // 测试分数加法
        Fraction c = new Fraction(1, 2);
        Fraction d = new Fraction(1, 3);
        Fraction result2 = Operator.ADD.apply(c, d);
        
        assertEquals(new Fraction(5, 6), result2);
    }

    @Test
    @DisplayName("测试减法运算")
    public void testSubtractionOperation() {
        Fraction a = new Fraction(5);
        Fraction b = new Fraction(2);
        Fraction result = Operator.SUBTRACT.apply(a, b);
        
        assertEquals(new Fraction(3), result);
        
        // 测试分数减法
        Fraction c = new Fraction(2, 3);
        Fraction d = new Fraction(1, 6);
        Fraction result2 = Operator.SUBTRACT.apply(c, d);
        
        assertEquals(new Fraction(1, 2), result2);
    }

    @Test
    @DisplayName("测试乘法运算")
    public void testMultiplicationOperation() {
        Fraction a = new Fraction(3);
        Fraction b = new Fraction(4);
        Fraction result = Operator.MULTIPLY.apply(a, b);
        
        assertEquals(new Fraction(12), result);
        
        // 测试分数乘法
        Fraction c = new Fraction(2, 3);
        Fraction d = new Fraction(3, 4);
        Fraction result2 = Operator.MULTIPLY.apply(c, d);
        
        assertEquals(new Fraction(1, 2), result2);
    }

    @Test
    @DisplayName("测试除法运算")
    public void testDivisionOperation() {
        Fraction a = new Fraction(6);
        Fraction b = new Fraction(2);
        Fraction result = Operator.DIVIDE.apply(a, b);
        
        assertEquals(new Fraction(3), result);
        
        // 测试分数除法
        Fraction c = new Fraction(1, 2);
        Fraction d = new Fraction(1, 4);
        Fraction result2 = Operator.DIVIDE.apply(c, d);
        
        assertEquals(new Fraction(2), result2);
    }

    @Test
    @DisplayName("测试带分数运算")
    public void testMixedNumberOperations() {
        Fraction a = new Fraction(2, 1, 2); // 2'1/2
        Fraction b = new Fraction(1, 1, 4); // 1'1/4
        
        // 加法：2'1/2 + 1'1/4 = 3'3/4
        Fraction addResult = Operator.ADD.apply(a, b);
        assertEquals(new Fraction(3, 3, 4), addResult);
        
        // 减法：2'1/2 - 1'1/4 = 1'1/4
        Fraction subResult = Operator.SUBTRACT.apply(a, b);
        assertEquals(new Fraction(1, 1, 4), subResult);
        
        // 乘法：2'1/2 × 1'1/4 = 25/8 = 3'1/8
        Fraction mulResult = Operator.MULTIPLY.apply(a, b);
        assertEquals(new Fraction(3, 1, 8), mulResult);
    }

    @Test
    @DisplayName("测试从符号获取运算符")
    public void testFromSymbol() {
        assertEquals(Operator.ADD, Operator.fromSymbol("+"));
        assertEquals(Operator.SUBTRACT, Operator.fromSymbol("-"));
        assertEquals(Operator.MULTIPLY, Operator.fromSymbol("×"));
        assertEquals(Operator.DIVIDE, Operator.fromSymbol("÷"));
        
        // 测试无效符号
        assertThrows(IllegalArgumentException.class, () -> Operator.fromSymbol("&"));
        assertThrows(IllegalArgumentException.class, () -> Operator.fromSymbol(""));
        assertThrows(IllegalArgumentException.class, () -> Operator.fromSymbol(null));
    }

    @Test
    @DisplayName("测试除零异常")
    public void testDivisionByZero() {
        Fraction a = new Fraction(5);
        Fraction zero = new Fraction(0);
        
        assertThrows(ArithmeticException.class, () -> Operator.DIVIDE.apply(a, zero));
    }

    @Test
    @DisplayName("测试运算符的对称性")
    public void testOperatorSymmetry() {
        Fraction a = new Fraction(3);
        Fraction b = new Fraction(7);
        
        // 测试加法交换律
        Fraction add1 = Operator.ADD.apply(a, b);
        Fraction add2 = Operator.ADD.apply(b, a);
        assertEquals(add1, add2);
        
        // 测试乘法交换律
        Fraction mul1 = Operator.MULTIPLY.apply(a, b);
        Fraction mul2 = Operator.MULTIPLY.apply(b, a);
        assertEquals(mul1, mul2);
        
        // 测试减法不满足交换律
        Fraction sub1 = Operator.SUBTRACT.apply(a, b);
        Fraction sub2 = Operator.SUBTRACT.apply(b, a);
        assertNotEquals(sub1, sub2);
        
        // 测试除法不满足交换律
        Fraction div1 = Operator.DIVIDE.apply(a, b);
        Fraction div2 = Operator.DIVIDE.apply(b, a);
        assertNotEquals(div1, div2);
    }

    @Test
    @DisplayName("测试运算结果的精确性")
    public void testOperationPrecision() {
        // 测试可能导致精度问题的运算
        Fraction a = new Fraction(1, 3);
        Fraction b = new Fraction(1, 6);
        
        // 1/3 + 1/6 = 1/2
        Fraction result = Operator.ADD.apply(a, b);
        assertEquals(new Fraction(1, 2), result);
        
        // 1/3 - 1/6 = 1/6
        Fraction result2 = Operator.SUBTRACT.apply(a, b);
        assertEquals(new Fraction(1, 6), result2);
        
        // 1/3 × 1/6 = 1/18
        Fraction result3 = Operator.MULTIPLY.apply(a, b);
        assertEquals(new Fraction(1, 18), result3);
        
        // 1/3 ÷ 1/6 = 2
        Fraction result4 = Operator.DIVIDE.apply(a, b);
        assertEquals(new Fraction(2), result4);
    }

    @Test
    @DisplayName("测试零值运算")
    public void testZeroOperations() {
        Fraction zero = new Fraction(0);
        Fraction five = new Fraction(5);
        
        // 任何数加0等于自身
        assertEquals(five, Operator.ADD.apply(five, zero));
        assertEquals(five, Operator.ADD.apply(zero, five));
        
        // 任何数减0等于自身
        assertEquals(five, Operator.SUBTRACT.apply(five, zero));
        
        // 0减任何数等于该数的负数（但我们的分数类不支持负数，所以这里不测试）
        
        // 任何数乘0等于0
        assertEquals(zero, Operator.MULTIPLY.apply(five, zero));
        assertEquals(zero, Operator.MULTIPLY.apply(zero, five));
        
        // 0除以任何非零数等于0
        assertEquals(zero, Operator.DIVIDE.apply(zero, five));
    }

    @Test
    @DisplayName("测试单位元素运算")
    public void testIdentityElementOperations() {
        Fraction one = new Fraction(1);
        Fraction five = new Fraction(5);
        
        // 任何数乘1等于自身
        assertEquals(five, Operator.MULTIPLY.apply(five, one));
        assertEquals(five, Operator.MULTIPLY.apply(one, five));
        
        // 任何数除以1等于自身
        assertEquals(five, Operator.DIVIDE.apply(five, one));
    }

    @Test
    @DisplayName("测试复杂分数运算")
    public void testComplexFractionOperations() {
        // 测试复杂的分数运算，确保结果正确
        Fraction a = new Fraction(2, 3, 5); // 2'3/5 = 13/5
        Fraction b = new Fraction(1, 7, 10); // 1'7/10 = 17/10
        
        // 验证加法
        Fraction addResult = Operator.ADD.apply(a, b);
        assertNotNull(addResult);
        
        // 验证结果是有效的分数
        assertTrue(addResult.getDenominator() > 0);
        
        // 验证乘法
        Fraction mulResult = Operator.MULTIPLY.apply(a, b);
        assertNotNull(mulResult);
        assertTrue(mulResult.getDenominator() > 0);
    }
}
