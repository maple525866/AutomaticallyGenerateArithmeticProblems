package com.code;

/**
 * 表达式抽象类
 * 表示算术表达式的基类
 */
public abstract class Expression {
    
    /**
     * 计算表达式的值
     * @return 计算结果
     */
    public abstract Fraction evaluate();
    
    /**
     * 获取表达式的字符串表示
     * @return 表达式字符串
     */
    public abstract String toString();
    
    /**
     * 获取表达式的规范化字符串表示（用于重复检测）
     * 对于交换律运算，按照一定顺序排列操作数
     * @return 规范化表达式字符串
     */
    public abstract String getCanonicalForm();
    
    /**
     * 获取表达式中的运算符个数
     * @return 运算符个数
     */
    public abstract int getOperatorCount();
    
    /**
     * 克隆表达式
     * @return 表达式副本
     */
    public abstract Expression clone();
}
