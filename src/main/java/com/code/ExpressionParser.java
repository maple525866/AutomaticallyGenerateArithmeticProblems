package com.code;

import java.util.*;
import java.util.regex.Pattern;

/**
 * 表达式解析器
 * 将字符串形式的数学表达式解析为Expression对象
 */
public class ExpressionParser {
    
    /**
     * 解析表达式字符串
     * @param exprStr 表达式字符串
     * @return 解析后的表达式对象
     */
    public static Expression parse(String exprStr) {
        if (exprStr == null || exprStr.trim().isEmpty()) {
            throw new IllegalArgumentException("表达式不能为空");
        }
        
        ExpressionParser parser = new ExpressionParser(exprStr.trim());
        return parser.parseExpression();
    }
    
    private final String expression;
    private final List<Token> tokens;
    private int position;
    
    private ExpressionParser(String expression) {
        this.expression = expression;
        this.tokens = tokenize(expression);
        this.position = 0;
    }
    
    /**
     * 标记化表达式字符串
     */
    private List<Token> tokenize(String expr) {
        List<Token> tokens = new ArrayList<>();
        int i = 0;
        
        while (i < expr.length()) {
            char c = expr.charAt(i);
            
            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }
            
            if (c == '(') {
                tokens.add(new Token(TokenType.LEFT_PAREN, "("));
                i++;
            } else if (c == ')') {
                tokens.add(new Token(TokenType.RIGHT_PAREN, ")"));
                i++;
            } else if (isOperator(c)) {
                tokens.add(new Token(TokenType.OPERATOR, String.valueOf(c)));
                i++;
            } else if (c == '×') {
                tokens.add(new Token(TokenType.OPERATOR, "×"));
                i++;
            } else if (c == '÷') {
                tokens.add(new Token(TokenType.OPERATOR, "÷"));
                i++;
            } else if (Character.isDigit(c)) {
                // 解析数字（包括分数和带分数）
                StringBuilder number = new StringBuilder();
                while (i < expr.length() && (Character.isDigit(expr.charAt(i)) || 
                       expr.charAt(i) == '/' || expr.charAt(i) == '\'')) {
                    number.append(expr.charAt(i));
                    i++;
                }
                tokens.add(new Token(TokenType.NUMBER, number.toString()));
            } else {
                throw new IllegalArgumentException("无法识别的字符: " + c + " 位置: " + i);
            }
        }
        
        return tokens;
    }
    
    private boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/';
    }
    
    /**
     * 解析表达式（入口方法）
     */
    private Expression parseExpression() {
        Expression expr = parseAdditionSubtraction();
        
        if (position < tokens.size()) {
            throw new IllegalArgumentException("表达式解析不完整，剩余: " + 
                tokens.subList(position, tokens.size()));
        }
        
        return expr;
    }
    
    /**
     * 解析加法和减法（最低优先级）
     */
    private Expression parseAdditionSubtraction() {
        Expression left = parseMultiplicationDivision();
        
        while (position < tokens.size()) {
            Token token = tokens.get(position);
            if (token.type != TokenType.OPERATOR) {
                break;
            }
            
            String op = token.value;
            if (!op.equals("+") && !op.equals("-")) {
                break;
            }
            
            position++; // 消费运算符
            Expression right = parseMultiplicationDivision();
            
            Operator operator = op.equals("+") ? Operator.ADD : Operator.SUBTRACT;
            left = new BinaryExpression(left, operator, right);
        }
        
        return left;
    }
    
    /**
     * 解析乘法和除法（较高优先级）
     */
    private Expression parseMultiplicationDivision() {
        Expression left = parseFactor();
        
        while (position < tokens.size()) {
            Token token = tokens.get(position);
            if (token.type != TokenType.OPERATOR) {
                break;
            }
            
            String op = token.value;
            if (!op.equals("*") && !op.equals("/") && !op.equals("×") && !op.equals("÷")) {
                break;
            }
            
            position++; // 消费运算符
            Expression right = parseFactor();
            
            Operator operator;
            if (op.equals("*") || op.equals("×")) {
                operator = Operator.MULTIPLY;
            } else { // "/" 或 "÷"
                operator = Operator.DIVIDE;
            }
            
            left = new BinaryExpression(left, operator, right);
        }
        
        return left;
    }
    
    /**
     * 解析因子（数字或带括号的表达式）
     */
    private Expression parseFactor() {
        if (position >= tokens.size()) {
            throw new IllegalArgumentException("表达式意外结束");
        }
        
        Token token = tokens.get(position);
        
        if (token.type == TokenType.NUMBER) {
            position++; // 消费数字token
            Fraction fraction = Fraction.parse(token.value);
            return new NumberExpression(fraction);
        } else if (token.type == TokenType.LEFT_PAREN) {
            position++; // 消费左括号
            Expression expr = parseAdditionSubtraction();
            
            if (position >= tokens.size() || tokens.get(position).type != TokenType.RIGHT_PAREN) {
                throw new IllegalArgumentException("缺少右括号");
            }
            
            position++; // 消费右括号
            return expr;
        } else {
            throw new IllegalArgumentException("期望数字或左括号，但得到: " + token.value);
        }
    }
    
    /**
     * Token类型枚举
     */
    private enum TokenType {
        NUMBER,
        OPERATOR,
        LEFT_PAREN,
        RIGHT_PAREN
    }
    
    /**
     * Token类
     */
    private static class Token {
        final TokenType type;
        final String value;
        
        Token(TokenType type, String value) {
            this.type = type;
            this.value = value;
        }
        
        @Override
        public String toString() {
            return type + "(" + value + ")";
        }
    }
}
