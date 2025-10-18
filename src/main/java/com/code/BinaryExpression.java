package com.code;

import java.util.Objects;

/**
 * 二元运算表达式类
 * 表示形如 "left operator right" 的二元运算表达式
 */
public class BinaryExpression extends Expression {
    private final Expression left;
    private final Operator operator;
    private final Expression right;
    
    public BinaryExpression(Expression left, Operator operator, Expression right) {
        this.left = left;
        this.operator = operator;
        this.right = right;
    }
    
    @Override
    public Fraction evaluate() {
        Fraction leftValue = left.evaluate();
        Fraction rightValue = right.evaluate();
        return operator.apply(leftValue, rightValue);
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        
        // 判断是否需要给左操作数加括号
        if (needsParentheses(left, operator, true)) {
            sb.append("(").append(left.toString()).append(")");
        } else {
            sb.append(left.toString());
        }
        
        sb.append(" ").append(operator.getSymbol()).append(" ");
        
        // 判断是否需要给右操作数加括号
        if (needsParentheses(right, operator, false)) {
            sb.append("(").append(right.toString()).append(")");
        } else {
            sb.append(right.toString());
        }
        
        return sb.toString();
    }
    
    /**
     * 判断子表达式是否需要加括号
     * @param subExpr 子表达式
     * @param parentOp 父表达式的运算符
     * @param isLeft 是否为左操作数
     */
    private boolean needsParentheses(Expression subExpr, Operator parentOp, boolean isLeft) {
        if (!(subExpr instanceof BinaryExpression)) {
            return false;
        }
        
        BinaryExpression binExpr = (BinaryExpression) subExpr;
        Operator subOp = binExpr.operator;
        
        // 优先级比较
        if (subOp.getPriority() < parentOp.getPriority()) {
            return true;
        }
        
        // 同优先级的情况
        if (subOp.getPriority() == parentOp.getPriority()) {
            // 右结合的运算符（减法、除法）在右侧需要加括号
            if (!isLeft && (parentOp == Operator.SUBTRACT || parentOp == Operator.DIVIDE)) {
                return true;
            }
        }
        
        return false;
    }
    
    @Override
    public String getCanonicalForm() {
        // 对于交换律运算，按照字典序排列操作数
        if (operator.isCommutative()) {
            String leftCanonical = left.getCanonicalForm();
            String rightCanonical = right.getCanonicalForm();
            
            if (leftCanonical.compareTo(rightCanonical) <= 0) {
                return "(" + leftCanonical + " " + operator.getSymbol() + " " + rightCanonical + ")";
            } else {
                return "(" + rightCanonical + " " + operator.getSymbol() + " " + leftCanonical + ")";
            }
        } else {
            return "(" + left.getCanonicalForm() + " " + operator.getSymbol() + " " + right.getCanonicalForm() + ")";
        }
    }
    
    @Override
    public int getOperatorCount() {
        return 1 + left.getOperatorCount() + right.getOperatorCount();
    }
    
    @Override
    public Expression clone() {
        return new BinaryExpression(left.clone(), operator, right.clone());
    }
    
    // Getters
    public Expression getLeft() { return left; }
    public Operator getOperator() { return operator; }
    public Expression getRight() { return right; }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        BinaryExpression that = (BinaryExpression) obj;
        return Objects.equals(left, that.left) &&
               operator == that.operator &&
               Objects.equals(right, that.right);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(left, operator, right);
    }
}
