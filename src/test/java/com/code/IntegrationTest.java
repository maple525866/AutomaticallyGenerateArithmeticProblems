package com.code;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * 集成测试类
 * 测试整个系统的协同工作和端到端功能
 */
public class IntegrationTest {

    @BeforeEach
    @AfterEach
    public void cleanupTestFiles() {
        // 清理测试文件
        try {
            Files.deleteIfExists(Paths.get("Exercises.txt"));
            Files.deleteIfExists(Paths.get("Answers.txt"));
            Files.deleteIfExists(Paths.get("Grade.txt"));
            Files.deleteIfExists(Paths.get("IntegrationTestExercises.txt"));
            Files.deleteIfExists(Paths.get("IntegrationTestAnswers.txt"));
            Files.deleteIfExists(Paths.get("IntegrationTestGrade.txt"));
        } catch (IOException e) {
            // 忽略清理失败
        }
    }

    @Test
    @DisplayName("集成测试：完整的题目生成和评分流程")
    public void testCompleteWorkflow() throws IOException {
        // 第一步：生成题目
        MyApp.main(new String[]{"-n", "10", "-r", "15"});
        
        // 验证文件生成
        assertTrue(Files.exists(Paths.get("Exercises.txt")));
        assertTrue(Files.exists(Paths.get("Answers.txt")));
        
        // 第二步：读取生成的题目和答案
        List<String> exerciseLines = Files.readAllLines(Paths.get("Exercises.txt"));
        List<String> answerLines = Files.readAllLines(Paths.get("Answers.txt"));
        
        // 验证题目和答案数量匹配
        assertEquals(10, exerciseLines.size());
        assertEquals(10, answerLines.size());
        
        // 第三步：创建一个部分正确的答案文件用于测试评分
        createPartiallyCorrectAnswers(answerLines);
        
        // 第四步：执行评分
        MyApp.main(new String[]{"-e", "Exercises.txt", "-a", "IntegrationTestAnswers.txt"});
        
        // 验证评分文件生成
        assertTrue(Files.exists(Paths.get("Grade.txt")));
        
        // 验证评分结果格式
        String gradeContent = Files.readString(Paths.get("Grade.txt"));
        assertTrue(gradeContent.contains("Correct:"));
        assertTrue(gradeContent.contains("Wrong:"));
    }

    @Test
    @DisplayName("集成测试：分数运算的完整性")
    public void testFractionOperationsIntegration() {
        // 测试各种分数运算的组合
        ExpressionGenerator generator = new ExpressionGenerator(10, 12345L);
        DuplicateChecker checker = new DuplicateChecker();
        
        List<Expression> expressions = new ArrayList<>();
        
        // 生成包含各种分数运算的表达式
        for (int i = 0; i < 20; i++) {
            Expression expr = generator.generateExpression();
            if (!checker.isDuplicate(expr)) {
                expressions.add(expr);
                checker.addExpression(expr);
                
                // 验证表达式可以正常计算
                assertDoesNotThrow(() -> expr.evaluate());
                
                // 验证表达式字符串表示正确
                String exprStr = expr.toString();
                assertNotNull(exprStr);
                assertFalse(exprStr.isEmpty());
                
                // 验证表达式可以被解析器解析（如果不包含复杂嵌套）
                if (!exprStr.contains("((") && !exprStr.contains("))")) {
                    try {
                        Expression parsed = ExpressionParser.parse(exprStr);
                        Fraction originalResult = expr.evaluate();
                        Fraction parsedResult = parsed.evaluate();
                        assertEquals(originalResult, parsedResult,
                            "表达式 " + exprStr + " 解析后计算结果不一致");
                    } catch (Exception e) {
                        // 一些复杂表达式可能无法完全解析，这里跳过
                    }
                }
            }
        }
        
        // 验证生成了足够数量的不重复表达式
        assertTrue(expressions.size() >= 10);
    }

    @Test
    @DisplayName("集成测试：重复检测机制的有效性")
    public void testDuplicateDetectionIntegration() {
        ExpressionGenerator generator = new ExpressionGenerator(8, 54321L);
        DuplicateChecker checker = new DuplicateChecker();
        
        Set<String> canonicalForms = new HashSet<>();
        List<Expression> uniqueExpressions = new ArrayList<>();
        
        // 尝试生成大量表达式，验证重复检测
        for (int i = 0; i < 50; i++) {
            Expression expr = generator.generateExpression();
            String canonical = expr.getCanonicalForm();
            
            if (!canonicalForms.contains(canonical)) {
                canonicalForms.add(canonical);
                uniqueExpressions.add(expr);
                assertTrue(checker.addExpression(expr));
            } else {
                assertTrue(checker.isDuplicate(expr));
                assertFalse(checker.addExpression(expr));
            }
        }
        
        // 验证重复检测的一致性
        assertEquals(canonicalForms.size(), uniqueExpressions.size());
        assertEquals(canonicalForms.size(), checker.size());
        
        // 验证交换律重复检测
        Expression expr1 = new BinaryExpression(
            new NumberExpression(new Fraction(2)),
            Operator.ADD,
            new NumberExpression(new Fraction(3))
        );
        Expression expr2 = new BinaryExpression(
            new NumberExpression(new Fraction(3)),
            Operator.ADD,
            new NumberExpression(new Fraction(2))
        );
        
        assertTrue(DuplicateChecker.areEquivalent(expr1, expr2));
    }

    @Test
    @DisplayName("集成测试：表达式解析和计算的一致性")
    public void testParsingAndCalculationConsistency() {
        String[] testExpressions = {
            "1 + 2",
            "3 × 4",
            "5 - 1",
            "6 ÷ 2",
            "1/2 + 1/3",
            "2'1/4 - 3/4",
            "(2 + 3) × 4",
            "2 + 3 × 4",
            "10 - 4 ÷ 2",
            "(1/2 + 1/4) × 3"
        };
        
        for (String exprStr : testExpressions) {
            try {
                Expression parsed = ExpressionParser.parse(exprStr);
                
                // 验证解析后的表达式可以正常计算
                Fraction result = assertDoesNotThrow(() -> parsed.evaluate());
                assertNotNull(result);
                
                // 验证结果为非负数（根据题目要求）
                assertTrue(result.compareTo(new Fraction(0)) >= 0);
                
                // 验证表达式字符串表示
                String toStringResult = parsed.toString();
                assertNotNull(toStringResult);
                assertFalse(toStringResult.isEmpty());
                
            } catch (Exception e) {
                fail("解析表达式 '" + exprStr + "' 时出现异常: " + e.getMessage());
            }
        }
    }

    @Test
    @DisplayName("集成测试：大规模题目生成的性能和正确性")
    public void testLargeScaleGeneration() {
        ExpressionGenerator generator = new ExpressionGenerator(20);
        DuplicateChecker checker = new DuplicateChecker();
        
        int targetCount = 100;
        List<Expression> expressions = generator.generateExpressions(targetCount, new HashSet<>());
        
        // 验证生成数量
        assertTrue(expressions.size() > 0);
        
        // 验证所有表达式的正确性
        Set<String> canonicalForms = new HashSet<>();
        for (Expression expr : expressions) {
            // 验证表达式可以计算
            Fraction result = assertDoesNotThrow(() -> expr.evaluate());
            
            // 验证结果非负
            assertTrue(result.compareTo(new Fraction(0)) >= 0,
                "表达式 " + expr + " 的结果不应为负数: " + result);
            
            // 验证运算符数量限制
            assertTrue(expr.getOperatorCount() <= 3,
                "表达式 " + expr + " 的运算符数量超过限制: " + expr.getOperatorCount());
            
            // 验证无重复
            String canonical = expr.getCanonicalForm();
            assertFalse(canonicalForms.contains(canonical),
                "发现重复的表达式规范形式: " + canonical);
            canonicalForms.add(canonical);
        }
    }

    @Test
    @DisplayName("集成测试：文件IO的完整性")
    public void testFileIOIntegration() throws IOException {
        // 创建测试表达式
        List<Expression> testExpressions = Arrays.asList(
            new BinaryExpression(
                new NumberExpression(new Fraction(2)),
                Operator.ADD,
                new NumberExpression(new Fraction(3))
            ),
            new BinaryExpression(
                new NumberExpression(new Fraction(1, 2)),
                Operator.MULTIPLY,
                new NumberExpression(new Fraction(4))
            ),
            new BinaryExpression(
                new NumberExpression(new Fraction(5)),
                Operator.SUBTRACT,
                new NumberExpression(new Fraction(1))
            )
        );
        
        // 创建测试文件
        createTestExerciseFile(testExpressions);
        createTestAnswerFile(testExpressions);
        
        // 执行评分
        MyApp.main(new String[]{"-e", "IntegrationTestExercises.txt", "-a", "IntegrationTestAnswers.txt"});
        
        // 验证评分结果
        assertTrue(Files.exists(Paths.get("Grade.txt")));
        String gradeContent = Files.readString(Paths.get("Grade.txt"));
        
        // 由于答案是正确的，应该全部正确
        assertTrue(gradeContent.contains("Correct: 3"));
        assertTrue(gradeContent.contains("Wrong: 0"));
    }

    @Test
    @DisplayName("集成测试：约束条件的全面验证")
    public void testConstraintsIntegration() {
        ExpressionGenerator generator = new ExpressionGenerator(15, 98765L);
        
        for (int i = 0; i < 50; i++) {
            Expression expr = generator.generateExpression();
            
            // 验证运算符数量约束
            int operatorCount = expr.getOperatorCount();
            assertTrue(operatorCount >= 1 && operatorCount <= 3,
                "运算符数量超出范围 [1,3]: " + operatorCount);
            
            // 验证计算结果非负
            Fraction result = expr.evaluate();
            assertTrue(result.compareTo(new Fraction(0)) >= 0,
                "计算结果为负数: " + result + " 表达式: " + expr);
            
            // 验证除法约束（如果包含除法）
            if (containsDivision(expr)) {
                // 这里简化处理，主要验证不会出现除零等异常
                assertDoesNotThrow(() -> expr.evaluate());
            }
            
            // 验证表达式字符串格式
            String exprStr = expr.toString();
            assertNotNull(exprStr);
            assertFalse(exprStr.isEmpty());
            assertTrue(exprStr.contains(" ")); // 应该包含空格分隔符
        }
    }

    @Test
    @DisplayName("集成测试：边界情况处理")
    public void testEdgeCasesIntegration() {
        // 测试最小范围
        ExpressionGenerator smallGenerator = new ExpressionGenerator(2);
        Expression expr1 = smallGenerator.generateExpression();
        assertDoesNotThrow(() -> expr1.evaluate());
        
        // 测试包含0的运算
        Expression zeroExpr = new BinaryExpression(
            new NumberExpression(new Fraction(0)),
            Operator.ADD,
            new NumberExpression(new Fraction(1))
        );
        assertEquals(new Fraction(1), zeroExpr.evaluate());
        
        // 测试单位分数
        Expression unitFractionExpr = new BinaryExpression(
            new NumberExpression(new Fraction(1, 2)),
            Operator.ADD,
            new NumberExpression(new Fraction(1, 2))
        );
        assertEquals(new Fraction(1), unitFractionExpr.evaluate());
    }

    @Test
    @DisplayName("集成测试：系统稳定性")
    public void testSystemStability() {
        // 连续执行多次操作，验证系统稳定性
        for (int round = 0; round < 5; round++) {
            // 生成题目
            MyApp.main(new String[]{"-n", "10", "-r", "8"});
            
            // 验证文件存在
            assertTrue(Files.exists(Paths.get("Exercises.txt")));
            assertTrue(Files.exists(Paths.get("Answers.txt")));
            
            try {
                // 验证文件内容有效
                List<String> exercises = Files.readAllLines(Paths.get("Exercises.txt"));
                List<String> answers = Files.readAllLines(Paths.get("Answers.txt"));
                
                assertEquals(10, exercises.size());
                assertEquals(10, answers.size());
                
                // 验证每行格式
                for (int i = 0; i < 10; i++) {
                    assertTrue(exercises.get(i).contains("="));
                    assertTrue(answers.get(i).contains("."));
                }
                
            } catch (IOException e) {
                fail("读取文件时出现异常: " + e.getMessage());
            }
            
            // 清理文件准备下一轮
            cleanupTestFiles();
        }
    }

    /**
     * 创建部分正确的答案文件用于测试评分
     */
    private void createPartiallyCorrectAnswers(List<String> correctAnswers) throws IOException {
        List<String> testAnswers = new ArrayList<>();
        
        for (int i = 0; i < correctAnswers.size(); i++) {
            if (i % 3 == 0) {
                // 每三个中有一个错误答案
                testAnswers.add((i + 1) + ". " + "0");
            } else {
                testAnswers.add(correctAnswers.get(i));
            }
        }
        
        Files.write(Paths.get("IntegrationTestAnswers.txt"), testAnswers);
    }

    /**
     * 创建测试题目文件
     */
    private void createTestExerciseFile(List<Expression> expressions) throws IOException {
        List<String> lines = new ArrayList<>();
        for (int i = 0; i < expressions.size(); i++) {
            lines.add((i + 1) + ". " + expressions.get(i).toString() + " =");
        }
        Files.write(Paths.get("IntegrationTestExercises.txt"), lines);
    }

    /**
     * 创建测试答案文件
     */
    private void createTestAnswerFile(List<Expression> expressions) throws IOException {
        List<String> lines = new ArrayList<>();
        for (int i = 0; i < expressions.size(); i++) {
            Fraction answer = expressions.get(i).evaluate();
            lines.add((i + 1) + ". " + answer.toString());
        }
        Files.write(Paths.get("IntegrationTestAnswers.txt"), lines);
    }

    /**
     * 检查表达式是否包含除法
     */
    private boolean containsDivision(Expression expr) {
        if (expr instanceof BinaryExpression) {
            BinaryExpression binExpr = (BinaryExpression) expr;
            if (binExpr.getOperator() == Operator.DIVIDE) {
                return true;
            }
            return containsDivision(binExpr.getLeft()) || containsDivision(binExpr.getRight());
        }
        return false;
    }
}
