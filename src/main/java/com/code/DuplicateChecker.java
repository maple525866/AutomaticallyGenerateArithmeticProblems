package com.code;

import java.util.*;

/**
 * 重复检测器
 * 用于检测通过交换律等数学性质能够变换为同一道题的重复表达式
 */
public class DuplicateChecker {
    private final Set<String> canonicalForms;
    
    public DuplicateChecker() {
        this.canonicalForms = new HashSet<>();
    }
    
    /**
     * 检查表达式是否重复
     * @param expression 要检查的表达式
     * @return 如果重复返回true，否则返回false
     */
    public boolean isDuplicate(Expression expression) {
        String canonical = expression.getCanonicalForm();
        return canonicalForms.contains(canonical);
    }
    
    /**
     * 添加表达式到重复检测集合中
     * @param expression 要添加的表达式
     * @return 如果成功添加返回true，如果已存在返回false
     */
    public boolean addExpression(Expression expression) {
        String canonical = expression.getCanonicalForm();
        return canonicalForms.add(canonical);
    }
    
    /**
     * 批量检查表达式列表中的重复
     * @param expressions 表达式列表
     * @return 去重后的表达式列表
     */
    public List<Expression> removeDuplicates(List<Expression> expressions) {
        List<Expression> unique = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        
        for (Expression expr : expressions) {
            String canonical = expr.getCanonicalForm();
            if (!seen.contains(canonical)) {
                seen.add(canonical);
                unique.add(expr);
            }
        }
        
        return unique;
    }
    
    /**
     * 获取当前已存储的表达式数量
     */
    public int size() {
        return canonicalForms.size();
    }
    
    /**
     * 清空重复检测集合
     */
    public void clear() {
        canonicalForms.clear();
    }
    
    /**
     * 检查两个表达式是否等价
     * @param expr1 第一个表达式
     * @param expr2 第二个表达式
     * @return 如果等价返回true，否则返回false
     */
    public static boolean areEquivalent(Expression expr1, Expression expr2) {
        return expr1.getCanonicalForm().equals(expr2.getCanonicalForm());
    }
    
    /**
     * 获取所有已存储的规范化形式（用于调试）
     */
    public Set<String> getCanonicalForms() {
        return new HashSet<>(canonicalForms);
    }
}
