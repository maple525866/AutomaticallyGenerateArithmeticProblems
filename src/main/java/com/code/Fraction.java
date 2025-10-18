package com.code;

import java.util.Objects;

/**
 * 分数类，用于表示和计算真分数
 * 支持自然数、真分数和带分数的表示
 */
public class Fraction {
    private int whole;      // 整数部分
    private int numerator;  // 分子
    private int denominator; // 分母

    /**
     * 构造一个自然数
     */
    public Fraction(int whole) {
        this.whole = whole;
        this.numerator = 0;
        this.denominator = 1;
    }

    /**
     * 构造一个真分数
     */
    public Fraction(int numerator, int denominator) {
        if (denominator == 0) {
            throw new IllegalArgumentException("分母不能为0");
        }
        this.whole = 0;
        this.numerator = numerator;
        this.denominator = denominator;
        simplify();
    }

    /**
     * 构造一个带分数
     */
    public Fraction(int whole, int numerator, int denominator) {
        if (denominator == 0) {
            throw new IllegalArgumentException("分母不能为0");
        }
        this.whole = whole;
        this.numerator = numerator;
        this.denominator = denominator;
        simplify();
    }

    /**
     * 化简分数
     */
    private void simplify() {
        // 处理负数情况，确保分母为正
        if (denominator < 0) {
            numerator = -numerator;
            denominator = -denominator;
        }
        
        // 将假分数转换为带分数
        if (Math.abs(numerator) >= denominator) {
            int wholeFromFraction = numerator / denominator;
            whole += wholeFromFraction;
            numerator = numerator % denominator;
        }
        
        // 约分
        if (numerator != 0) {
            int gcd = gcd(Math.abs(numerator), denominator);
            numerator /= gcd;
            denominator /= gcd;
        }
    }

    /**
     * 计算最大公约数
     */
    private int gcd(int a, int b) {
        while (b != 0) {
            int temp = b;
            b = a % b;
            a = temp;
        }
        return a;
    }

    /**
     * 加法运算
     */
    public Fraction add(Fraction other) {
        // 转换为假分数进行计算
        int thisNum = this.whole * this.denominator + this.numerator;
        int otherNum = other.whole * other.denominator + other.numerator;
        
        int newNumerator = thisNum * other.denominator + otherNum * this.denominator;
        int newDenominator = this.denominator * other.denominator;
        
        return new Fraction(newNumerator, newDenominator);
    }

    /**
     * 减法运算
     */
    public Fraction subtract(Fraction other) {
        int thisNum = this.whole * this.denominator + this.numerator;
        int otherNum = other.whole * other.denominator + other.numerator;
        
        int newNumerator = thisNum * other.denominator - otherNum * this.denominator;
        int newDenominator = this.denominator * other.denominator;
        
        return new Fraction(newNumerator, newDenominator);
    }

    /**
     * 乘法运算
     */
    public Fraction multiply(Fraction other) {
        int thisNum = this.whole * this.denominator + this.numerator;
        int otherNum = other.whole * other.denominator + other.numerator;
        
        int newNumerator = thisNum * otherNum;
        int newDenominator = this.denominator * other.denominator;
        
        return new Fraction(newNumerator, newDenominator);
    }

    /**
     * 除法运算
     */
    public Fraction divide(Fraction other) {
        int thisNum = this.whole * this.denominator + this.numerator;
        int otherNum = other.whole * other.denominator + other.numerator;
        
        if (otherNum == 0) {
            throw new ArithmeticException("除数不能为0");
        }
        
        int newNumerator = thisNum * other.denominator;
        int newDenominator = this.denominator * otherNum;
        
        return new Fraction(newNumerator, newDenominator);
    }

    /**
     * 比较大小
     */
    public int compareTo(Fraction other) {
        int thisNum = this.whole * this.denominator + this.numerator;
        int otherNum = other.whole * other.denominator + other.numerator;
        
        long left = (long) thisNum * other.denominator;
        long right = (long) otherNum * this.denominator;
        
        return Long.compare(left, right);
    }

    /**
     * 判断是否大于等于另一个分数
     */
    public boolean greaterThanOrEqual(Fraction other) {
        return compareTo(other) >= 0;
    }

    /**
     * 判断是否为整数
     */
    public boolean isInteger() {
        return numerator == 0;
    }

    /**
     * 判断是否为真分数（结果小于1且不为整数）
     */
    public boolean isProperFraction() {
        return whole == 0 && numerator != 0 && numerator < denominator;
    }

    /**
     * 转换为字符串表示
     * 格式：自然数：5，真分数：3/5，带分数：2'3/8
     */
    @Override
    public String toString() {
        if (numerator == 0) {
            return String.valueOf(whole);
        } else if (whole == 0) {
            return numerator + "/" + denominator;
        } else {
            return whole + "'" + numerator + "/" + denominator;
        }
    }

    /**
     * 解析字符串为分数
     */
    public static Fraction parse(String str) {
        str = str.trim();
        
        // 检查是否是带分数格式 (如 2'3/8)
        if (str.contains("'")) {
            String[] parts = str.split("'");
            int whole = Integer.parseInt(parts[0]);
            String[] fraction = parts[1].split("/");
            int numerator = Integer.parseInt(fraction[0]);
            int denominator = Integer.parseInt(fraction[1]);
            return new Fraction(whole, numerator, denominator);
        }
        // 检查是否是分数格式 (如 3/5)
        else if (str.contains("/")) {
            String[] parts = str.split("/");
            int numerator = Integer.parseInt(parts[0]);
            int denominator = Integer.parseInt(parts[1]);
            return new Fraction(numerator, denominator);
        }
        // 自然数格式
        else {
            int whole = Integer.parseInt(str);
            return new Fraction(whole);
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Fraction fraction = (Fraction) obj;
        
        // 转换为假分数比较
        int thisNum = this.whole * this.denominator + this.numerator;
        int otherNum = fraction.whole * fraction.denominator + fraction.numerator;
        
        return thisNum * fraction.denominator == otherNum * this.denominator;
    }

    @Override
    public int hashCode() {
        int thisNum = this.whole * this.denominator + this.numerator;
        return Objects.hash(thisNum, this.denominator);
    }

    // Getters
    public int getWhole() { return whole; }
    public int getNumerator() { return numerator; }
    public int getDenominator() { return denominator; }
}
