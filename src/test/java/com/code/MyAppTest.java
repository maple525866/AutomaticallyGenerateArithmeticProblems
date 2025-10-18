package com.code;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;
import java.io.*;
import java.nio.file.*;

/**
 * 主程序测试类
 * 测试MyApp的命令行参数处理和主要功能
 */
public class MyAppTest {

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final ByteArrayOutputStream errContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    private final PrintStream originalErr = System.err;

    @BeforeEach
    public void setUpStreams() {
        System.setOut(new PrintStream(outContent));
        System.setErr(new PrintStream(errContent));
        
        // 清理可能存在的测试文件
        deleteTestFilesIfExist();
    }

    @AfterEach
    public void restoreStreams() {
        System.setOut(originalOut);
        System.setErr(originalErr);
        
        // 清理测试文件
        deleteTestFilesIfExist();
    }

    private void deleteTestFilesIfExist() {
        try {
            Files.deleteIfExists(Paths.get("Exercises.txt"));
            Files.deleteIfExists(Paths.get("Answers.txt"));
            Files.deleteIfExists(Paths.get("Grade.txt"));
            Files.deleteIfExists(Paths.get("TestExercises.txt"));
            Files.deleteIfExists(Paths.get("TestAnswers.txt"));
        } catch (IOException e) {
            // 忽略删除失败
        }
    }

    @Test
    @DisplayName("测试无参数显示帮助")
    public void testNoArgumentsShowsHelp() {
        MyApp.main(new String[]{});
        
        String output = outContent.toString();
        assertTrue(output.contains("四则运算题目生成器"));
        assertTrue(output.contains("使用方法"));
        assertTrue(output.contains("-n"));
        assertTrue(output.contains("-r"));
    }

    @Test
    @DisplayName("测试生成题目功能")
    public void testGenerateExercises() {
        MyApp.main(new String[]{"-n", "5", "-r", "10"});
        
        // 检查文件是否生成
        assertTrue(Files.exists(Paths.get("Exercises.txt")));
        assertTrue(Files.exists(Paths.get("Answers.txt")));
        
        // 检查输出信息
        String output = outContent.toString();
        assertTrue(output.contains("开始生成"));
        assertTrue(output.contains("题目已保存"));
        assertTrue(output.contains("答案已保存"));
    }

    @Test
    @DisplayName("测试生成的题目文件格式")
    public void testGeneratedExerciseFileFormat() throws IOException {
        MyApp.main(new String[]{"-n", "3", "-r", "5"});
        
        // 检查题目文件内容
        assertTrue(Files.exists(Paths.get("Exercises.txt")));
        String content = Files.readString(Paths.get("Exercises.txt"));
        
        String[] lines = content.split("\n");
        assertTrue(lines.length >= 3);
        
        for (int i = 0; i < 3; i++) {
            String line = lines[i].trim();
            assertTrue(line.startsWith((i + 1) + "."));
            assertTrue(line.endsWith("="));
        }
    }

    @Test
    @DisplayName("测试生成的答案文件格式")
    public void testGeneratedAnswerFileFormat() throws IOException {
        MyApp.main(new String[]{"-n", "3", "-r", "5"});
        
        // 检查答案文件内容
        assertTrue(Files.exists(Paths.get("Answers.txt")));
        String content = Files.readString(Paths.get("Answers.txt"));
        
        String[] lines = content.split("\n");
        assertTrue(lines.length >= 3);
        
        for (int i = 0; i < 3; i++) {
            String line = lines[i].trim();
            if (!line.isEmpty()) {
                assertTrue(line.startsWith((i + 1) + "."));
                assertTrue(line.contains(".") && line.split("\\.").length >= 2);
            }
        }
    }

    @Test
    @DisplayName("测试无效参数处理")
    public void testInvalidArgumentHandling() {
        // 测试缺少参数值
        MyApp.main(new String[]{"-n"});
        String errOutput = errContent.toString();
        assertTrue(errOutput.contains("错误") || errOutput.contains("参数"));
        
        errContent.reset();
        
        // 测试无效数字
        MyApp.main(new String[]{"-n", "abc", "-r", "10"});
        errOutput = errContent.toString();
        assertTrue(errOutput.contains("错误") || errOutput.contains("数字"));
        
        errContent.reset();
        
        // 测试未知参数
        MyApp.main(new String[]{"-x", "10"});
        errOutput = errContent.toString();
        assertTrue(errOutput.contains("错误") || errOutput.contains("未知"));
    }

    @Test
    @DisplayName("测试参数范围验证")
    public void testParameterRangeValidation() {
        // 测试负数范围
        MyApp.main(new String[]{"-n", "5", "-r", "-1"});
        String errOutput = errContent.toString();
        assertTrue(errOutput.contains("错误"));
        
        errContent.reset();
        
        // 测试零范围
        MyApp.main(new String[]{"-n", "5", "-r", "0"});
        errOutput = errContent.toString();
        assertTrue(errOutput.contains("错误"));
    }

    @Test
    @DisplayName("测试评分功能")
    public void testGradingFunction() throws IOException {
        // 首先生成一些题目
        MyApp.main(new String[]{"-n", "3", "-r", "5"});
        outContent.reset();
        errContent.reset();
        
        // 创建测试答案文件
        createTestAnswerFile();
        
        // 执行评分
        MyApp.main(new String[]{"-e", "Exercises.txt", "-a", "TestAnswers.txt"});
        
        // 检查评分文件是否生成
        assertTrue(Files.exists(Paths.get("Grade.txt")));
        
        // 检查输出信息
        String output = outContent.toString();
        assertTrue(output.contains("评分") || output.contains("完成"));
    }

    @Test
    @DisplayName("测试评分文件格式")
    public void testGradeFileFormat() throws IOException {
        // 首先生成一些题目
        MyApp.main(new String[]{"-n", "2", "-r", "5"});
        outContent.reset();
        
        // 创建测试答案文件
        createSimpleTestAnswerFile();
        
        // 执行评分
        MyApp.main(new String[]{"-e", "Exercises.txt", "-a", "TestAnswers.txt"});
        
        // 检查评分文件内容
        assertTrue(Files.exists(Paths.get("Grade.txt")));
        String content = Files.readString(Paths.get("Grade.txt"));
        
        assertTrue(content.contains("Correct:"));
        assertTrue(content.contains("Wrong:"));
    }

    @Test
    @DisplayName("测试缺少必需参数")
    public void testMissingRequiredParameters() {
        // 只提供-n参数，缺少-r
        MyApp.main(new String[]{"-n", "10"});
        String errOutput = errContent.toString();
        assertTrue(errOutput.contains("错误"));
        
        errContent.reset();
        
        // 只提供-r参数，缺少-n
        MyApp.main(new String[]{"-r", "10"});
        errOutput = errContent.toString();
        assertTrue(errOutput.contains("错误"));
    }

    @Test
    @DisplayName("测试评分模式缺少参数")
    public void testGradingModeMissingParameters() {
        // 只提供-e参数，缺少-a
        MyApp.main(new String[]{"-e", "test.txt"});
        String errOutput = errContent.toString();
        assertTrue(errOutput.contains("错误"));
        
        errContent.reset();
        
        // 只提供-a参数，缺少-e
        MyApp.main(new String[]{"-a", "test.txt"});
        errOutput = errContent.toString();
        assertTrue(errOutput.contains("错误"));
    }

    @Test
    @DisplayName("测试混合参数模式")
    public void testMixedParameterModes() {
        // 同时提供生成参数和评分参数
        MyApp.main(new String[]{"-n", "5", "-r", "10", "-e", "test1.txt", "-a", "test2.txt"});
        String errOutput = errContent.toString();
        assertTrue(errOutput.contains("错误"));
    }

    @Test
    @DisplayName("测试大量题目生成")
    public void testLargeNumberOfExercises() {
        MyApp.main(new String[]{"-n", "50", "-r", "20"});
        
        // 检查文件是否生成
        assertTrue(Files.exists(Paths.get("Exercises.txt")));
        assertTrue(Files.exists(Paths.get("Answers.txt")));
        
        String output = outContent.toString();
        assertTrue(output.contains("题目已保存") || output.contains("生成"));
    }

    @Test
    @DisplayName("测试小范围内生成题目")
    public void testSmallRangeGeneration() {
        MyApp.main(new String[]{"-n", "5", "-r", "3"});
        
        // 即使在很小的范围内也应该能生成一些题目
        assertTrue(Files.exists(Paths.get("Exercises.txt")));
        assertTrue(Files.exists(Paths.get("Answers.txt")));
    }

    @Test
    @DisplayName("测试文件不存在时的评分")
    public void testGradingWithNonExistentFiles() {
        MyApp.main(new String[]{"-e", "nonexistent1.txt", "-a", "nonexistent2.txt"});
        String errOutput = errContent.toString();
        assertTrue(errOutput.contains("错误"));
    }

    /**
     * 创建测试答案文件
     */
    private void createTestAnswerFile() throws IOException {
        // 读取生成的答案文件，稍作修改创建测试答案
        if (Files.exists(Paths.get("Answers.txt"))) {
            String originalAnswers = Files.readString(Paths.get("Answers.txt"));
            String[] lines = originalAnswers.split("\n");
            
            StringBuilder testAnswers = new StringBuilder();
            for (String line : lines) {
                if (!line.trim().isEmpty()) {
                    testAnswers.append(line).append("\n");
                }
            }
            
            Files.writeString(Paths.get("TestAnswers.txt"), testAnswers.toString());
        }
    }

    /**
     * 创建简单的测试答案文件
     */
    private void createSimpleTestAnswerFile() throws IOException {
        String testContent = "1. 5\n2. 3\n";
        Files.writeString(Paths.get("TestAnswers.txt"), testContent);
    }

    @Test
    @DisplayName("测试程序的异常恢复能力")
    public void testProgramResilienceToExceptions() {
        // 测试在各种边界条件下程序不会崩溃
        
        // 测试边界数值
        MyApp.main(new String[]{"-n", "1", "-r", "1"});
        // 程序应该正常执行或给出合理的错误信息，而不是崩溃
        
        MyApp.main(new String[]{"-n", "0", "-r", "10"});
        // 应该给出错误信息而不是崩溃
        String errOutput = errContent.toString();
        // 检查是否有适当的错误处理
        assertTrue(errOutput.contains("错误") || outContent.toString().contains("帮助"));
    }

    @Test
    @DisplayName("测试帮助信息的完整性")
    public void testHelpMessageCompleteness() {
        MyApp.main(new String[]{});
        
        String output = outContent.toString();
        
        // 检查帮助信息是否包含所有必要的内容
        assertTrue(output.contains("-n"));
        assertTrue(output.contains("-r"));
        assertTrue(output.contains("-e"));
        assertTrue(output.contains("-a"));
        assertTrue(output.contains("示例") || output.contains("例子"));
    }
}
