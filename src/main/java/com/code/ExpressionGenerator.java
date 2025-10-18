package com.code;

import java.util.*;

/**
 * 表达式生成器
 * 负责生成符合要求的四则运算表达式
 */
public class ExpressionGenerator {
    private final Random random;
    private final int range;  // 数值范围
    
    public ExpressionGenerator(int range) {
        this.random = new Random();
        this.range = range;
    }
    
    public ExpressionGenerator(int range, long seed) {
        this.random = new Random(seed);
        this.range = range;
    }
    
    /**
     * 生成一个随机表达式
     * @return 生成的表达式
     */
    public Expression generateExpression() {
        int operatorCount = random.nextInt(3) + 1; // 1-3个运算符
        return generateExpressionWithOperators(operatorCount);
    }
    
    /**
     * 生成具有指定运算符个数的表达式
     */
    private Expression generateExpressionWithOperators(int operatorCount) {
        if (operatorCount == 1) {
            return generateSimpleBinaryExpression();
        } else {
            // 递归生成复合表达式
            return generateComplexExpression(operatorCount);
        }
    }
    
    /**
     * 生成简单的二元表达式（只有一个运算符）
     */
    private Expression generateSimpleBinaryExpression() {
        Expression left = generateNumber();
        Operator operator = getRandomOperator();
        Expression right = generateNumber();
        
        // 验证并调整表达式以符合要求
        return adjustExpression(left, operator, right);
    }
    
    /**
     * 生成复杂表达式（多个运算符）
     */
    private Expression generateComplexExpression(int operatorCount) {
        // 随机选择结构：
        // 1. (expr op num)
        // 2. (num op expr)  
        // 3. (expr1 op expr2)
        
        int structure = random.nextInt(3);
        Expression left, right;
        Operator operator = getRandomOperator();
        
        switch (structure) {
            case 0: // (expr op num)
                left = generateExpressionWithOperators(operatorCount - 1);
                right = generateNumber();
                break;
            case 1: // (num op expr)
                left = generateNumber();
                right = generateExpressionWithOperators(operatorCount - 1);
                break;
            default: // (expr1 op expr2)
                // 确保operatorCount >= 2才使用这种结构
                if (operatorCount < 2) {
                    // 退化为简单结构
                    left = generateNumber();
                    right = generateNumber();
                } else {
                    int leftOps = 1;  // 左侧至少1个运算符
                    int rightOps = operatorCount - 2;  // 右侧运算符数量，减2是因为当前层和左侧各需要1个
                    if (rightOps > 0 && operatorCount > 2) {
                        // 随机分配左右运算符数量
                        leftOps = 1 + random.nextInt(operatorCount - 2);
                        rightOps = operatorCount - 1 - leftOps;
                    }
                    left = generateExpressionWithOperators(leftOps);
                    if (rightOps > 0) {
                        right = generateExpressionWithOperators(rightOps);
                    } else {
                        right = generateNumber();
                    }
                }
                break;
        }
        
        return adjustExpression(left, operator, right);
    }
    
    /**
     * 调整表达式以符合要求
     */
    private Expression adjustExpression(Expression left, Operator operator, Expression right) {
        int maxAttempts = 50; // 最大尝试次数，避免无限循环
        
        for (int i = 0; i < maxAttempts; i++) {
            try {
                Fraction leftValue = left.evaluate();
                Fraction rightValue = right.evaluate();
                
                // 检查减法是否会产生负数
                if (operator == Operator.SUBTRACT) {
                    if (leftValue.compareTo(rightValue) < 0) {
                        // 交换左右操作数
                        Expression temp = left;
                        left = right;
                        right = temp;
                        continue;
                    }
                }
                
                // 检查除法结果是否为真分数
                if (operator == Operator.DIVIDE) {
                    Fraction result = operator.apply(leftValue, rightValue);
                    // 如果结果不是真分数，重新生成右操作数
                    if (result.isInteger() || result.compareTo(new Fraction(1)) >= 0) {
                        right = generateNumber();
                        continue;
                    }
                }
                
                // 检查是否会出现除零情况
                if (operator == Operator.DIVIDE && rightValue.equals(new Fraction(0))) {
                    right = generateNumber();
                    continue;
                }
                
                // 表达式符合要求
                return new BinaryExpression(left, operator, right);
                
            } catch (Exception e) {
                // 出现异常，重新生成操作数
                if (random.nextBoolean()) {
                    left = generateNumber();
                } else {
                    right = generateNumber();
                }
            }
        }
        
        // 如果多次尝试都失败，生成一个简单的加法表达式
        return new BinaryExpression(generateNumber(), Operator.ADD, generateNumber());
    }
    
    /**
     * 生成随机数字表达式
     */
    private Expression generateNumber() {
        int type = random.nextInt(3); // 0: 自然数, 1: 真分数, 2: 带分数
        
        switch (type) {
            case 0: // 自然数 (0 到 range-1)
                return new NumberExpression(random.nextInt(range));
                
            case 1: // 真分数
                int denominator = 2 + random.nextInt(range - 2); // 分母至少为2
                int numerator = 1 + random.nextInt(denominator - 1); // 分子小于分母
                return new NumberExpression(numerator, denominator);
                
            case 2: // 带分数
                int whole = 1 + random.nextInt(range - 1);
                int denom = 2 + random.nextInt(Math.min(range - 2, 10)); // 限制分母大小
                int numer = 1 + random.nextInt(denom - 1);
                return new NumberExpression(whole, numer, denom);
                
            default:
                return new NumberExpression(random.nextInt(range));
        }
    }
    
    /**
     * 获取随机运算符
     */
    private Operator getRandomOperator() {
        Operator[] operators = Operator.values();
        return operators[random.nextInt(operators.length)];
    }
    
    /**
     * 生成指定数量的不重复表达式
     */
    public List<Expression> generateExpressions(int count, Set<String> existingCanonicalForms) {
        List<Expression> expressions = new ArrayList<>();
        Set<String> canonicalForms = new HashSet<>(existingCanonicalForms);
        
        int attempts = 0;
        int maxAttempts = count * 10; // 最大尝试次数
        
        while (expressions.size() < count && attempts < maxAttempts) {
            attempts++;
            Expression expr = generateExpression();
            String canonical = expr.getCanonicalForm();
            
            if (!canonicalForms.contains(canonical)) {
                try {
                    // 验证表达式可以正常计算
                    expr.evaluate();
                    expressions.add(expr);
                    canonicalForms.add(canonical);
                } catch (Exception e) {
                    // 表达式计算出错，跳过
                    continue;
                }
            }
        }
        
        return expressions;
    }
}
