package com.code;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 表达式解析器测试类
 * 测试从字符串解析表达式的功能
 */
public class ExpressionParserTest {

    @Test
    @DisplayName("测试解析简单数字")
    public void testParseSimpleNumbers() {
        // 自然数
        Expression expr1 = ExpressionParser.parse("5");
        assertTrue(expr1 instanceof NumberExpression);
        assertEquals(new Fraction(5), expr1.evaluate());

        // 真分数
        Expression expr2 = ExpressionParser.parse("3/4");
        assertTrue(expr2 instanceof NumberExpression);
        assertEquals(new Fraction(3, 4), expr2.evaluate());

        // 带分数
        Expression expr3 = ExpressionParser.parse("2'1/3");
        assertTrue(expr3 instanceof NumberExpression);
        assertEquals(new Fraction(2, 1, 3), expr3.evaluate());
    }

    @Test
    @DisplayName("测试解析简单加法表达式")
    public void testParseSimpleAddition() {
        Expression expr = ExpressionParser.parse("2 + 3");
        assertTrue(expr instanceof BinaryExpression);
        assertEquals(new Fraction(5), expr.evaluate());

        BinaryExpression binExpr = (BinaryExpression) expr;
        assertEquals(Operator.ADD, binExpr.getOperator());
    }

    @Test
    @DisplayName("测试解析分数加法")
    public void testParseFractionAddition() {
        Expression expr = ExpressionParser.parse("1/2 + 1/3");
        assertEquals(new Fraction(5, 6), expr.evaluate());
        
        Expression expr2 = ExpressionParser.parse("2'1/4 + 1'3/4");
        assertEquals(new Fraction(4), expr2.evaluate());
    }

    @Test
    @DisplayName("测试解析减法表达式")
    public void testParseSubtraction() {
        Expression expr = ExpressionParser.parse("5 - 2");
        assertEquals(new Fraction(3), expr.evaluate());
        
        Expression expr2 = ExpressionParser.parse("3/4 - 1/4");
        assertEquals(new Fraction(1, 2), expr2.evaluate());
    }

    @Test
    @DisplayName("测试解析乘法表达式")
    public void testParseMultiplication() {
        // 测试 × 符号
        Expression expr1 = ExpressionParser.parse("3 × 4");
        assertEquals(new Fraction(12), expr1.evaluate());
        
        // 测试 * 符号
        Expression expr2 = ExpressionParser.parse("2 * 5");
        assertEquals(new Fraction(10), expr2.evaluate());
        
        Expression expr3 = ExpressionParser.parse("2/3 × 3/4");
        assertEquals(new Fraction(1, 2), expr3.evaluate());
    }

    @Test
    @DisplayName("测试解析除法表达式")
    public void testParseDivision() {
        // 测试 ÷ 符号
        Expression expr1 = ExpressionParser.parse("6 ÷ 2");
        assertEquals(new Fraction(3), expr1.evaluate());
        
        // 测试 / 符号 (在运算符位置)
        Expression expr2 = ExpressionParser.parse("8 / 4");
        assertEquals(new Fraction(2), expr2.evaluate());
        
        Expression expr3 = ExpressionParser.parse("1/2 ÷ 1/4");
        assertEquals(new Fraction(2), expr3.evaluate());
    }

    @Test
    @DisplayName("测试解析带括号的表达式")
    public void testParseParentheses() {
        Expression expr1 = ExpressionParser.parse("(2 + 3)");
        assertEquals(new Fraction(5), expr1.evaluate());
        
        Expression expr2 = ExpressionParser.parse("(2 + 3) × 4");
        assertEquals(new Fraction(20), expr2.evaluate());
        
        Expression expr3 = ExpressionParser.parse("2 × (3 + 4)");
        assertEquals(new Fraction(14), expr3.evaluate());
    }

    @Test
    @DisplayName("测试运算符优先级")
    public void testOperatorPrecedence() {
        // 乘法优先于加法
        Expression expr1 = ExpressionParser.parse("2 + 3 × 4");
        assertEquals(new Fraction(14), expr1.evaluate()); // 2 + (3 × 4) = 14
        
        // 除法优先于减法
        Expression expr2 = ExpressionParser.parse("10 - 8 ÷ 2");
        assertEquals(new Fraction(6), expr2.evaluate()); // 10 - (8 ÷ 2) = 6
        
        // 括号改变优先级
        Expression expr3 = ExpressionParser.parse("(2 + 3) × 4");
        assertEquals(new Fraction(20), expr3.evaluate());
    }

    @Test
    @DisplayName("测试复杂嵌套表达式")
    public void testComplexNestedExpressions() {
        Expression expr1 = ExpressionParser.parse("((2 + 3) × 4) - 5");
        assertEquals(new Fraction(15), expr1.evaluate()); // ((2+3)×4)-5 = (5×4)-5 = 20-5 = 15
        
        Expression expr2 = ExpressionParser.parse("2 + (3 × (4 - 1))");
        assertEquals(new Fraction(11), expr2.evaluate()); // 2+(3×(4-1)) = 2+(3×3) = 2+9 = 11
        
        Expression expr3 = ExpressionParser.parse("(1/2 + 1/4) × (2 - 1/2)");
        Fraction expected = new Fraction(9, 8); // (3/4) × (3/2) = 9/8
        assertEquals(expected, expr3.evaluate());
    }

    @Test
    @DisplayName("测试左结合性")
    public void testLeftAssociativity() {
        // 同优先级运算符从左到右结合
        Expression expr1 = ExpressionParser.parse("10 - 3 - 2");
        assertEquals(new Fraction(5), expr1.evaluate()); // (10-3)-2 = 7-2 = 5
        
        Expression expr2 = ExpressionParser.parse("12 ÷ 4 ÷ 3");
        assertEquals(new Fraction(1), expr2.evaluate()); // (12÷4)÷3 = 3÷3 = 1
        
        Expression expr3 = ExpressionParser.parse("2 × 3 × 4");
        assertEquals(new Fraction(24), expr3.evaluate()); // (2×3)×4 = 6×4 = 24
    }

    @Test
    @DisplayName("测试空格处理")
    public void testWhitespaceHandling() {
        // 测试各种空格情况
        Expression expr1 = ExpressionParser.parse("2+3");
        Expression expr2 = ExpressionParser.parse("2 + 3");
        Expression expr3 = ExpressionParser.parse("  2   +   3  ");
        
        assertEquals(new Fraction(5), expr1.evaluate());
        assertEquals(new Fraction(5), expr2.evaluate());
        assertEquals(new Fraction(5), expr3.evaluate());
    }

    @Test
    @DisplayName("测试错误输入处理")
    public void testErrorHandling() {
        // 空字符串
        assertThrows(IllegalArgumentException.class, () -> ExpressionParser.parse(""));
        assertThrows(IllegalArgumentException.class, () -> ExpressionParser.parse(null));
        assertThrows(IllegalArgumentException.class, () -> ExpressionParser.parse("   "));
        
        // 缺少操作数
        assertThrows(IllegalArgumentException.class, () -> ExpressionParser.parse("+ 3"));
        assertThrows(IllegalArgumentException.class, () -> ExpressionParser.parse("2 +"));
        
        // 缺少右括号
        assertThrows(IllegalArgumentException.class, () -> ExpressionParser.parse("(2 + 3"));
        
        // 缺少左括号
        assertThrows(IllegalArgumentException.class, () -> ExpressionParser.parse("2 + 3)"));
        
        // 无效字符
        assertThrows(IllegalArgumentException.class, () -> ExpressionParser.parse("2 & 3"));
        
        // 连续运算符
        assertThrows(IllegalArgumentException.class, () -> ExpressionParser.parse("2 + + 3"));
    }

    @Test
    @DisplayName("测试分数解析边界情况")
    public void testFractionParsingEdgeCases() {
        // 分子为0的分数
        Expression expr1 = ExpressionParser.parse("0/5");
        assertEquals(new Fraction(0), expr1.evaluate());
        
        // 分子等于分母的分数（应该化简为整数）
        Expression expr2 = ExpressionParser.parse("4/4");
        assertEquals(new Fraction(1), expr2.evaluate());
        
        // 需要约分的分数
        Expression expr3 = ExpressionParser.parse("6/8");
        assertEquals(new Fraction(3, 4), expr3.evaluate());
    }

    @Test
    @DisplayName("测试表达式字符串表示的一致性")
    public void testExpressionStringRepresentation() {
        String[] testCases = {
            "2 + 3",
            "4 × 5",
            "6 - 1",
            "(2 + 3) × 4",
            "1/2 + 1/3"
        };
        
        for (String testCase : testCases) {
            Expression expr = ExpressionParser.parse(testCase);
            assertNotNull(expr);
            
            // 验证解析后的表达式可以正常计算
            assertDoesNotThrow(() -> expr.evaluate());
            
            // 验证表达式有字符串表示
            String strRepr = expr.toString();
            assertNotNull(strRepr);
            assertFalse(strRepr.isEmpty());
        }
    }

    @Test
    @DisplayName("测试解析结果的数学正确性")
    public void testParsedExpressionMathematicalCorrectness() {
        // 验证一些已知结果的表达式
        assertEquals(new Fraction(7), ExpressionParser.parse("3 + 4").evaluate());
        assertEquals(new Fraction(12), ExpressionParser.parse("3 × 4").evaluate());
        assertEquals(new Fraction(2), ExpressionParser.parse("6 - 4").evaluate());
        assertEquals(new Fraction(3), ExpressionParser.parse("6 ÷ 2").evaluate());
        
        // 验证分数运算
        assertEquals(new Fraction(7, 12), ExpressionParser.parse("1/3 + 1/4").evaluate());
        assertEquals(new Fraction(1, 12), ExpressionParser.parse("1/3 - 1/4").evaluate());
        assertEquals(new Fraction(1, 12), ExpressionParser.parse("1/3 × 1/4").evaluate());
        assertEquals(new Fraction(4, 3), ExpressionParser.parse("1/3 ÷ 1/4").evaluate());
    }
}
