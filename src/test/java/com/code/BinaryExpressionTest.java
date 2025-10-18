package com.code;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 二元表达式测试类
 * 测试BinaryExpression的各种功能
 */
public class BinaryExpressionTest {

    @Test
    @DisplayName("测试简单二元表达式创建")
    public void testSimpleBinaryExpressionCreation() {
        Expression left = new NumberExpression(2);
        Expression right = new NumberExpression(3);
        BinaryExpression expr = new BinaryExpression(left, Operator.ADD, right);
        
        assertEquals(new Fraction(5), expr.evaluate());
        assertEquals("2 + 3", expr.toString());
        assertEquals(1, expr.getOperatorCount());
        
        assertEquals(left, expr.getLeft());
        assertEquals(Operator.ADD, expr.getOperator());
        assertEquals(right, expr.getRight());
    }

    @Test
    @DisplayName("测试所有运算符类型")
    public void testAllOperatorTypes() {
        Expression left = new NumberExpression(new Fraction(6));
        Expression right = new NumberExpression(new Fraction(2));
        
        // 加法
        BinaryExpression addExpr = new BinaryExpression(left, Operator.ADD, right);
        assertEquals(new Fraction(8), addExpr.evaluate());
        assertEquals("6 + 2", addExpr.toString());
        
        // 减法
        BinaryExpression subExpr = new BinaryExpression(left, Operator.SUBTRACT, right);
        assertEquals(new Fraction(4), subExpr.evaluate());
        assertEquals("6 - 2", subExpr.toString());
        
        // 乘法
        BinaryExpression mulExpr = new BinaryExpression(left, Operator.MULTIPLY, right);
        assertEquals(new Fraction(12), mulExpr.evaluate());
        assertEquals("6 × 2", mulExpr.toString());
        
        // 除法
        BinaryExpression divExpr = new BinaryExpression(left, Operator.DIVIDE, right);
        assertEquals(new Fraction(3), divExpr.evaluate());
        assertEquals("6 ÷ 2", divExpr.toString());
    }

    @Test
    @DisplayName("测试嵌套表达式")
    public void testNestedExpressions() {
        // (2 + 3) × 4
        Expression inner = new BinaryExpression(
            new NumberExpression(2),
            Operator.ADD,
            new NumberExpression(3)
        );
        BinaryExpression outer = new BinaryExpression(
            inner,
            Operator.MULTIPLY,
            new NumberExpression(4)
        );
        
        assertEquals(new Fraction(20), outer.evaluate());
        assertEquals("(2 + 3) × 4", outer.toString());
        assertEquals(2, outer.getOperatorCount());
    }

    @Test
    @DisplayName("测试运算符优先级括号处理")
    public void testOperatorPrecedenceParentheses() {
        // 低优先级包含高优先级：2 + 3 × 4
        Expression mult = new BinaryExpression(
            new NumberExpression(3),
            Operator.MULTIPLY,
            new NumberExpression(4)
        );
        BinaryExpression expr1 = new BinaryExpression(
            new NumberExpression(2),
            Operator.ADD,
            mult
        );
        
        assertEquals("2 + 3 × 4", expr1.toString()); // 不需要括号
        assertEquals(new Fraction(14), expr1.evaluate());
        
        // 高优先级包含低优先级：(2 + 3) × 4
        Expression add = new BinaryExpression(
            new NumberExpression(2),
            Operator.ADD,
            new NumberExpression(3)
        );
        BinaryExpression expr2 = new BinaryExpression(
            add,
            Operator.MULTIPLY,
            new NumberExpression(4)
        );
        
        assertEquals("(2 + 3) × 4", expr2.toString()); // 需要括号
        assertEquals(new Fraction(20), expr2.evaluate());
    }

    @Test
    @DisplayName("测试右结合性括号处理")
    public void testRightAssociativityParentheses() {
        // 测试减法：6 - (3 - 1)
        Expression inner = new BinaryExpression(
            new NumberExpression(3),
            Operator.SUBTRACT,
            new NumberExpression(1)
        );
        BinaryExpression expr = new BinaryExpression(
            new NumberExpression(6),
            Operator.SUBTRACT,
            inner
        );
        
        assertEquals("6 - (3 - 1)", expr.toString()); // 右侧减法需要括号
        assertEquals(new Fraction(4), expr.evaluate()); // 6 - (3 - 1) = 6 - 2 = 4
        
        // 测试除法：8 ÷ (4 ÷ 2)
        Expression innerDiv = new BinaryExpression(
            new NumberExpression(4),
            Operator.DIVIDE,
            new NumberExpression(2)
        );
        BinaryExpression divExpr = new BinaryExpression(
            new NumberExpression(8),
            Operator.DIVIDE,
            innerDiv
        );
        
        assertEquals("8 ÷ (4 ÷ 2)", divExpr.toString()); // 右侧除法需要括号
        assertEquals(new Fraction(4), divExpr.evaluate()); // 8 ÷ (4 ÷ 2) = 8 ÷ 2 = 4
    }

    @Test
    @DisplayName("测试左结合性不需要括号")
    public void testLeftAssociativityNoParentheses() {
        // 测试减法：(6 - 3) - 1
        Expression inner = new BinaryExpression(
            new NumberExpression(6),
            Operator.SUBTRACT,
            new NumberExpression(3)
        );
        BinaryExpression expr = new BinaryExpression(
            inner,
            Operator.SUBTRACT,
            new NumberExpression(1)
        );
        
        assertEquals("6 - 3 - 1", expr.toString()); // 左侧不需要括号
        assertEquals(new Fraction(2), expr.evaluate());
    }

    @Test
    @DisplayName("测试分数运算表达式")
    public void testFractionExpressions() {
        // 1/2 + 1/3 = 5/6
        BinaryExpression expr1 = new BinaryExpression(
            new NumberExpression(new Fraction(1, 2)),
            Operator.ADD,
            new NumberExpression(new Fraction(1, 3))
        );
        
        assertEquals(new Fraction(5, 6), expr1.evaluate());
        assertEquals("1/2 + 1/3", expr1.toString());
        
        // 2'1/4 × 1/2 = 9/8 = 1'1/8
        BinaryExpression expr2 = new BinaryExpression(
            new NumberExpression(new Fraction(2, 1, 4)),
            Operator.MULTIPLY,
            new NumberExpression(new Fraction(1, 2))
        );
        
        assertEquals(new Fraction(1, 1, 8), expr2.evaluate());
        assertEquals("2'1/4 × 1/2", expr2.toString());
    }

    @Test
    @DisplayName("测试表达式克隆")
    public void testExpressionClone() {
        BinaryExpression original = new BinaryExpression(
            new NumberExpression(new Fraction(3)),
            Operator.MULTIPLY,
            new BinaryExpression(
                new NumberExpression(new Fraction(2)),
                Operator.ADD,
                new NumberExpression(new Fraction(1))
            )
        );
        
        BinaryExpression cloned = (BinaryExpression) original.clone();
        
        // 验证克隆的正确性
        assertEquals(original.evaluate(), cloned.evaluate());
        assertEquals(original.toString(), cloned.toString());
        assertEquals(original.getOperatorCount(), cloned.getOperatorCount());
        assertEquals(original.getCanonicalForm(), cloned.getCanonicalForm());
        
        // 确保是深拷贝
        assertNotSame(original, cloned);
        assertNotSame(original.getLeft(), cloned.getLeft());
        assertNotSame(original.getRight(), cloned.getRight());
    }

    @Test
    @DisplayName("测试交换律规范化形式")
    public void testCommutativeCanonicalForm() {
        // 2 + 3 和 3 + 2 应该有相同的规范形式
        BinaryExpression expr1 = new BinaryExpression(
            new NumberExpression(2),
            Operator.ADD,
            new NumberExpression(3)
        );
        
        BinaryExpression expr2 = new BinaryExpression(
            new NumberExpression(3),
            Operator.ADD,
            new NumberExpression(2)
        );
        
        assertEquals(expr1.getCanonicalForm(), expr2.getCanonicalForm());
        
        // 4 × 5 和 5 × 4 应该有相同的规范形式
        BinaryExpression expr3 = new BinaryExpression(
            new NumberExpression(4),
            Operator.MULTIPLY,
            new NumberExpression(5)
        );
        
        BinaryExpression expr4 = new BinaryExpression(
            new NumberExpression(5),
            Operator.MULTIPLY,
            new NumberExpression(4)
        );
        
        assertEquals(expr3.getCanonicalForm(), expr4.getCanonicalForm());
    }

    @Test
    @DisplayName("测试非交换律规范化形式")
    public void testNonCommutativeCanonicalForm() {
        // 5 - 3 和 3 - 5 应该有不同的规范形式
        BinaryExpression expr1 = new BinaryExpression(
            new NumberExpression(5),
            Operator.SUBTRACT,
            new NumberExpression(3)
        );
        
        BinaryExpression expr2 = new BinaryExpression(
            new NumberExpression(3),
            Operator.SUBTRACT,
            new NumberExpression(5)
        );
        
        assertNotEquals(expr1.getCanonicalForm(), expr2.getCanonicalForm());
        
        // 6 ÷ 2 和 2 ÷ 6 应该有不同的规范形式
        BinaryExpression expr3 = new BinaryExpression(
            new NumberExpression(6),
            Operator.DIVIDE,
            new NumberExpression(2)
        );
        
        BinaryExpression expr4 = new BinaryExpression(
            new NumberExpression(2),
            Operator.DIVIDE,
            new NumberExpression(6)
        );
        
        assertNotEquals(expr3.getCanonicalForm(), expr4.getCanonicalForm());
    }

    @Test
    @DisplayName("测试表达式相等性")
    public void testExpressionEquality() {
        BinaryExpression expr1 = new BinaryExpression(
            new NumberExpression(2),
            Operator.ADD,
            new NumberExpression(3)
        );
        
        BinaryExpression expr2 = new BinaryExpression(
            new NumberExpression(2),
            Operator.ADD,
            new NumberExpression(3)
        );
        
        BinaryExpression expr3 = new BinaryExpression(
            new NumberExpression(2),
            Operator.MULTIPLY,
            new NumberExpression(3)
        );
        
        // 相同的表达式应该相等
        assertEquals(expr1, expr2);
        assertEquals(expr1.hashCode(), expr2.hashCode());
        
        // 不同的表达式不应该相等
        assertNotEquals(expr1, expr3);
        
        // 与自身相等
        assertEquals(expr1, expr1);
        
        // 与null不相等
        assertNotEquals(expr1, null);
    }

    @Test
    @DisplayName("测试复杂嵌套表达式")
    public void testComplexNestedExpressions() {
        // ((2 + 3) × 4) - (5 + 1) = (5 × 4) - 6 = 20 - 6 = 14
        Expression leftInner = new BinaryExpression(
            new NumberExpression(2),
            Operator.ADD,
            new NumberExpression(3)
        );
        Expression leftOuter = new BinaryExpression(
            leftInner,
            Operator.MULTIPLY,
            new NumberExpression(4)
        );
        
        Expression rightInner = new BinaryExpression(
            new NumberExpression(5),
            Operator.ADD,
            new NumberExpression(1)
        );
        
        BinaryExpression complexExpr = new BinaryExpression(
            leftOuter,
            Operator.SUBTRACT,
            rightInner
        );
        
        assertEquals(new Fraction(14), complexExpr.evaluate());
        assertEquals("(2 + 3) × 4 - (5 + 1)", complexExpr.toString());
        assertEquals(3, complexExpr.getOperatorCount());
    }

    @Test
    @DisplayName("测试运算符计数")
    public void testOperatorCount() {
        // 单一运算符
        BinaryExpression expr1 = new BinaryExpression(
            new NumberExpression(2),
            Operator.ADD,
            new NumberExpression(3)
        );
        assertEquals(1, expr1.getOperatorCount());
        
        // 嵌套表达式
        BinaryExpression expr2 = new BinaryExpression(
            expr1,
            Operator.MULTIPLY,
            new NumberExpression(4)
        );
        assertEquals(2, expr2.getOperatorCount());
        
        // 更复杂的嵌套
        BinaryExpression expr3 = new BinaryExpression(
            expr2,
            Operator.SUBTRACT,
            new BinaryExpression(
                new NumberExpression(1),
                Operator.DIVIDE,
                new NumberExpression(2)
            )
        );
        assertEquals(4, expr3.getOperatorCount());
    }

    @Test
    @DisplayName("测试表达式字符串表示的一致性")
    public void testStringRepresentationConsistency() {
        BinaryExpression expr = new BinaryExpression(
            new NumberExpression(new Fraction(2, 3)),
            Operator.MULTIPLY,
            new BinaryExpression(
                new NumberExpression(new Fraction(1, 2)),
                Operator.ADD,
                new NumberExpression(new Fraction(1, 4))
            )
        );
        
        // toString方法多次调用应该返回相同结果
        String str1 = expr.toString();
        String str2 = expr.toString();
        String str3 = expr.toString();
        
        assertEquals(str1, str2);
        assertEquals(str2, str3);
    }

    @Test
    @DisplayName("测试计算结果的稳定性")
    public void testCalculationStability() {
        BinaryExpression expr = new BinaryExpression(
            new NumberExpression(new Fraction(2, 3)),
            Operator.DIVIDE,
            new NumberExpression(new Fraction(1, 4))
        );
        
        // 多次计算应该得到相同结果
        Fraction result1 = expr.evaluate();
        Fraction result2 = expr.evaluate();
        Fraction result3 = expr.evaluate();
        
        assertEquals(result1, result2);
        assertEquals(result2, result3);
    }
}
