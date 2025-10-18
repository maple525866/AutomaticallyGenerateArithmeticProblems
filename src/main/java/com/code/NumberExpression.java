package com.code;

import java.util.Objects;

/**
 * 数字表达式类
 * 表示一个数字（自然数或真分数）
 */
public class NumberExpression extends Expression {
    private final Fraction value;
    
    public NumberExpression(Fraction value) {
        this.value = value;
    }
    
    public NumberExpression(int whole) {
        this.value = new Fraction(whole);
    }
    
    public NumberExpression(int numerator, int denominator) {
        this.value = new Fraction(numerator, denominator);
    }
    
    public NumberExpression(int whole, int numerator, int denominator) {
        this.value = new Fraction(whole, numerator, denominator);
    }
    
    @Override
    public Fraction evaluate() {
        return value;
    }
    
    @Override
    public String toString() {
        return value.toString();
    }
    
    @Override
    public String getCanonicalForm() {
        return value.toString();
    }
    
    @Override
    public int getOperatorCount() {
        return 0;
    }
    
    @Override
    public Expression clone() {
        return new NumberExpression(value);
    }
    
    public Fraction getValue() {
        return value;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        NumberExpression that = (NumberExpression) obj;
        return Objects.equals(value, that.value);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
