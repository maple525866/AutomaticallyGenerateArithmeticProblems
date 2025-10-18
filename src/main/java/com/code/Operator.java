package com.code;

/**
 * 运算符枚举
 */
public enum Operator {
    ADD("+", 1),
    SUBTRACT("-", 1),
    MULTIPLY("×", 2),
    DIVIDE("÷", 2);
    
    private final String symbol;
    private final int priority;  // 运算优先级
    
    Operator(String symbol, int priority) {
        this.symbol = symbol;
        this.priority = priority;
    }
    
    public String getSymbol() {
        return symbol;
    }
    
    public int getPriority() {
        return priority;
    }
    
    /**
     * 判断是否为交换律运算
     */
    public boolean isCommutative() {
        return this == ADD || this == MULTIPLY;
    }
    
    /**
     * 执行运算
     */
    public Fraction apply(Fraction left, Fraction right) {
        switch (this) {
            case ADD:
                return left.add(right);
            case SUBTRACT:
                return left.subtract(right);
            case MULTIPLY:
                return left.multiply(right);
            case DIVIDE:
                return left.divide(right);
            default:
                throw new IllegalStateException("未知运算符: " + this);
        }
    }
    
    /**
     * 从符号字符串获取运算符
     */
    public static Operator fromSymbol(String symbol) {
        for (Operator op : values()) {
            if (op.symbol.equals(symbol)) {
                return op;
            }
        }
        throw new IllegalArgumentException("未知运算符符号: " + symbol);
    }
}
