# 四则运算题目自动生成器

这是一个能够自动生成小学四则运算题目的Java命令行程序。

## 功能特性

- 支持自然数、真分数和带分数的四则运算
- 运算符支持：+（加）、-（减）、×（乘）、÷（除）
- 支持括号改变运算优先级
- 确保减法运算不产生负数
- 确保除法运算结果为真分数
- 每道题目最多包含3个运算符
- 智能重复检测，避免生成数学上等价的题目
- 支持题目评分功能

## 编译和运行

### 编译项目
```bash
mvn clean compile
```

### 打包项目
```bash
mvn clean package
```

### 运行程序

#### 生成题目
```bash
# 生成10道题目，数值范围0-9（不包括10）
java -jar target/AutomaticallyGenerateArithmeticProblems-1.0-SNAPSHOT.jar -n 10 -r 10

# 或者直接使用java命令
java -cp target/classes com.code.MyApp -n 10 -r 10
```

#### 评分
```bash
# 对指定的题目文件和答案文件进行评分
java -jar target/AutomaticallyGenerateArithmeticProblems-1.0-SNAPSHOT.jar -e Exercises.txt -a MyAnswers.txt

# 或者直接使用java命令
java -cp target/classes com.code.MyApp -e Exercises.txt -a MyAnswers.txt
```

## 命令行参数

- `-n <数量>`: 指定生成题目的数量
- `-r <范围>`: 指定数值范围（1到指定值，不包括指定值）
- `-e <文件>`: 指定题目文件路径（用于评分）
- `-a <文件>`: 指定答案文件路径（用于评分）

## 输出文件

### 题目文件 (Exercises.txt)
```
1. 2 + 3 =
2. 1/2 × 4 =
3. 5 - 2'1/3 =
```

### 答案文件 (Answers.txt)
```
1. 5
2. 2
3. 2'2/3
```

### 评分文件 (Grade.txt)
```
Correct: 8 (1, 2, 4, 5, 7, 8, 9, 10)
Wrong: 2 (3, 6)
```

## 数字格式说明

- **自然数**: `5`
- **真分数**: `3/5` （分子小于分母）
- **带分数**: `2'3/8` （整数部分'分子/分母）

## 重复检测机制

程序会自动检测以下类型的重复题目：
- 交换律重复：`2 + 3` 和 `3 + 2` 被视为重复
- 结合律重复：`1 + 2 + 3` 和 `3 + (1 + 2)` 被视为重复

## 项目结构

```
src/main/java/com/code/
├── MyApp.java              # 主程序入口
├── Fraction.java           # 分数类，处理分数运算
├── Expression.java         # 表达式抽象基类
├── NumberExpression.java   # 数字表达式类
├── BinaryExpression.java   # 二元运算表达式类
├── Operator.java           # 运算符枚举
├── ExpressionGenerator.java # 表达式生成器
├── ExpressionParser.java   # 表达式解析器
└── DuplicateChecker.java   # 重复检测器
```

## 设计要点

1. **分数运算**: 使用专门的Fraction类处理所有分数相关的运算和格式化
2. **表达式树**: 采用组合模式设计表达式类层次，支持复杂的嵌套运算
3. **重复检测**: 通过规范化表达式形式来识别数学上等价的表达式
4. **随机生成**: 智能的表达式生成算法，确保生成的题目符合所有约束条件
5. **错误处理**: 完善的异常处理和用户友好的错误提示

## 注意事项

- 确保Java版本为17或更高
- 数值范围参数必须大于1
- 生成大量题目时可能需要较长时间，程序会显示进度提示
- 如果指定的题目数量过大且数值范围过小，可能无法生成足够的不重复题目
