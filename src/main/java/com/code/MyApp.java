package com.code;

import java.io.*;
import java.util.*;

/**
 * 四则运算题目生成器主程序
 * 
 * 使用方法：
 * 1. 生成题目：MyApp -n <题目数量> -r <数值范围>
 * 2. 评分：MyApp -e <题目文件> -a <答案文件>
 */
public class MyApp {
    
    public static void main(String[] args) {
        try {
            if (args.length == 0) {
                printUsage();
                return;
            }
            
            // 解析命令行参数
            CommandLineArgs cmdArgs = parseArgs(args);
            
            if (cmdArgs.isGradingMode()) {
                // 评分模式
                performGrading(cmdArgs.getExerciseFile(), cmdArgs.getAnswerFile());
            } else {
                // 生成题目模式
                generateExercises(cmdArgs.getCount(), cmdArgs.getRange());
            }
            
        } catch (Exception e) {
            System.err.println("错误: " + e.getMessage());
            printUsage();
        }
    }
    
    /**
     * 解析命令行参数
     */
    private static CommandLineArgs parseArgs(String[] args) {
        CommandLineArgs cmdArgs = new CommandLineArgs();
        
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "-n":
                    if (i + 1 >= args.length) {
                        throw new IllegalArgumentException("参数 -n 后面必须跟一个数字");
                    }
                    try {
                        cmdArgs.setCount(Integer.parseInt(args[++i]));
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("参数 -n 后面必须是一个有效的数字");
                    }
                    break;
                    
                case "-r":
                    if (i + 1 >= args.length) {
                        throw new IllegalArgumentException("参数 -r 后面必须跟一个数字");
                    }
                    try {
                        int range = Integer.parseInt(args[++i]);
                        if (range < 1) {
                            throw new IllegalArgumentException("参数 -r 的值必须是大于0的自然数");
                        }
                        cmdArgs.setRange(range);
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("参数 -r 后面必须是一个有效的数字");
                    }
                    break;
                    
                case "-e":
                    if (i + 1 >= args.length) {
                        throw new IllegalArgumentException("参数 -e 后面必须跟一个文件名");
                    }
                    cmdArgs.setExerciseFile(args[++i]);
                    break;
                    
                case "-a":
                    if (i + 1 >= args.length) {
                        throw new IllegalArgumentException("参数 -a 后面必须跟一个文件名");
                    }
                    cmdArgs.setAnswerFile(args[++i]);
                    break;
                    
                default:
                    throw new IllegalArgumentException("未知参数: " + args[i]);
            }
        }
        
        // 验证参数组合的有效性
        cmdArgs.validate();
        
        return cmdArgs;
    }
    
    /**
     * 生成练习题目
     */
    private static void generateExercises(int count, int range) {
        System.out.println("开始生成 " + count + " 道题目，数值范围: 0-" + (range - 1));
        
        ExpressionGenerator generator = new ExpressionGenerator(range);
        DuplicateChecker duplicateChecker = new DuplicateChecker();
        
        List<Expression> expressions = new ArrayList<>();
        List<Fraction> answers = new ArrayList<>();
        
        // 生成不重复的表达式
        int attempts = 0;
        int maxAttempts = count * 20; // 最大尝试次数
        
        while (expressions.size() < count && attempts < maxAttempts) {
            attempts++;
            Expression expr = generator.generateExpression();
            
            if (!duplicateChecker.isDuplicate(expr)) {
                try {
                    Fraction answer = expr.evaluate();
                    // 检查答案是否为负数
                    if (answer.compareTo(new Fraction(0)) >= 0) {
                        expressions.add(expr);
                        answers.add(answer);
                        duplicateChecker.addExpression(expr);
                        
                        if (expressions.size() % 100 == 0) {
                            System.out.println("已生成 " + expressions.size() + " 道题目...");
                        }
                    }
                } catch (Exception e) {
                    // 表达式计算出错，跳过
                    continue;
                }
            }
        }
        
        if (expressions.size() < count) {
            System.out.println("警告: 只成功生成了 " + expressions.size() + " 道不重复的题目（目标: " + count + "）");
        }
        
        // 写入文件
        writeExercisesToFile(expressions, "Exercises.txt");
        writeAnswersToFile(answers, "Answers.txt");
        
        System.out.println("题目已保存到 Exercises.txt");
        System.out.println("答案已保存到 Answers.txt");
    }
    
    /**
     * 执行评分
     */
    private static void performGrading(String exerciseFile, String answerFile) {
        System.out.println("开始评分...");
        System.out.println("题目文件: " + exerciseFile);
        System.out.println("答案文件: " + answerFile);
        
        try {
            List<Expression> exercises = readExercisesFromFile(exerciseFile);
            List<Fraction> userAnswers = readAnswersFromFile(answerFile);
            
            if (exercises.size() != userAnswers.size()) {
                throw new IllegalArgumentException(
                    String.format("题目数量(%d)与答案数量(%d)不匹配", exercises.size(), userAnswers.size()));
            }
            
            List<Integer> correct = new ArrayList<>();
            List<Integer> wrong = new ArrayList<>();
            
            // 逐题检查
            for (int i = 0; i < exercises.size(); i++) {
                Fraction correctAnswer = exercises.get(i).evaluate();
                Fraction userAnswer = userAnswers.get(i);
                
                if (correctAnswer.equals(userAnswer)) {
                    correct.add(i + 1); // 题号从1开始
                } else {
                    wrong.add(i + 1);
                }
            }
            
            // 写入评分结果
            writeGradeToFile(correct, wrong, "Grade.txt");
            
            System.out.println("评分完成，结果已保存到 Grade.txt");
            System.out.println("正确: " + correct.size() + " 题");
            System.out.println("错误: " + wrong.size() + " 题");
            
        } catch (Exception e) {
            throw new RuntimeException("评分过程中出现错误: " + e.getMessage(), e);
        }
    }
    
    /**
     * 将题目写入文件
     */
    private static void writeExercisesToFile(List<Expression> expressions, String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename, false))) {
            for (int i = 0; i < expressions.size(); i++) {
                writer.println((i + 1) + ". " + expressions.get(i).toString() + " =");
            }
        } catch (IOException e) {
            throw new RuntimeException("无法写入题目文件: " + e.getMessage(), e);
        }
    }
    
    /**
     * 将答案写入文件
     */
    private static void writeAnswersToFile(List<Fraction> answers, String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename, false))) {
            for (int i = 0; i < answers.size(); i++) {
                writer.println((i + 1) + ". " + answers.get(i).toString());
            }
        } catch (IOException e) {
            throw new RuntimeException("无法写入答案文件: " + e.getMessage(), e);
        }
    }
    
    /**
     * 从文件读取题目
     */
    private static List<Expression> readExercisesFromFile(String filename) throws IOException {
        List<Expression> exercises = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                
                // 解析题目行：格式为 "数字. 表达式 ="
                int dotIndex = line.indexOf('.');
                int equalIndex = line.lastIndexOf('=');
                
                if (dotIndex > 0 && equalIndex > dotIndex) {
                    String exprStr = line.substring(dotIndex + 1, equalIndex).trim();
                    Expression expr = parseExpression(exprStr);
                    exercises.add(expr);
                }
            }
        }
        
        return exercises;
    }
    
    /**
     * 从文件读取答案
     */
    private static List<Fraction> readAnswersFromFile(String filename) throws IOException {
        List<Fraction> answers = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                
                // 解析答案行：格式为 "数字. 答案"
                int dotIndex = line.indexOf('.');
                if (dotIndex > 0) {
                    String answerStr = line.substring(dotIndex + 1).trim();
                    Fraction answer = Fraction.parse(answerStr);
                    answers.add(answer);
                }
            }
        }
        
        return answers;
    }
    
    /**
     * 将评分结果写入文件
     */
    private static void writeGradeToFile(List<Integer> correct, List<Integer> wrong, String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename, false))) {
            // 正确题目
            writer.print("Correct: " + correct.size());
            if (!correct.isEmpty()) {
                writer.print(" (");
                for (int i = 0; i < correct.size(); i++) {
                    if (i > 0) writer.print(", ");
                    writer.print(correct.get(i));
                }
                writer.print(")");
            }
            writer.println();
            
            // 错误题目
            writer.print("Wrong: " + wrong.size());
            if (!wrong.isEmpty()) {
                writer.print(" (");
                for (int i = 0; i < wrong.size(); i++) {
                    if (i > 0) writer.print(", ");
                    writer.print(wrong.get(i));
                }
                writer.print(")");
            }
            writer.println();
        } catch (IOException e) {
            throw new RuntimeException("无法写入评分文件: " + e.getMessage(), e);
        }
    }
    
    /**
     * 解析表达式字符串
     */
    private static Expression parseExpression(String exprStr) {
        return ExpressionParser.parse(exprStr);
    }
    
    /**
     * 打印使用帮助
     */
    private static void printUsage() {
        System.out.println("四则运算题目生成器");
        System.out.println();
        System.out.println("使用方法:");
        System.out.println("  生成题目: MyApp -n <题目数量> -r <数值范围>");
        System.out.println("  评分:     MyApp -e <题目文件.txt> -a <答案文件.txt>");
        System.out.println();
        System.out.println("参数说明:");
        System.out.println("  -n  生成题目的数量");
        System.out.println("  -r  题目中数值的范围（1到指定值，不包括指定值）");
        System.out.println("  -e  题目文件路径");
        System.out.println("  -a  答案文件路径");
        System.out.println();
        System.out.println("示例:");
        System.out.println("  MyApp -n 10 -r 10");
        System.out.println("  MyApp -e exercises.txt -a answers.txt");
    }
    
    /**
     * 命令行参数封装类
     */
    private static class CommandLineArgs {
        private int count = -1;
        private int range = -1;
        private String exerciseFile = null;
        private String answerFile = null;
        
        public void validate() {
            boolean hasGenerateArgs = count > 0 && range > 0;
            boolean hasGradeArgs = exerciseFile != null && answerFile != null;
            
            if (!hasGenerateArgs && !hasGradeArgs) {
                throw new IllegalArgumentException("必须提供生成题目参数(-n -r)或评分参数(-e -a)");
            }
            
            if (hasGenerateArgs && hasGradeArgs) {
                throw new IllegalArgumentException("不能同时提供生成题目参数和评分参数");
            }
            
            if (hasGenerateArgs) {
                if (count <= 0) {
                    throw new IllegalArgumentException("题目数量必须大于0");
                }
                if (range <= 0) {
                    throw new IllegalArgumentException("数值范围必须大于0");
                }
            }
        }
        
        public boolean isGradingMode() {
            return exerciseFile != null && answerFile != null;
        }
        
        // Getters and setters
        public int getCount() { return count; }
        public void setCount(int count) { this.count = count; }
        
        public int getRange() { return range; }
        public void setRange(int range) { this.range = range; }
        
        public String getExerciseFile() { return exerciseFile; }
        public void setExerciseFile(String exerciseFile) { this.exerciseFile = exerciseFile; }
        
        public String getAnswerFile() { return answerFile; }
        public void setAnswerFile(String answerFile) { this.answerFile = answerFile; }
    }
}
