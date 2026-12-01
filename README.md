# 选课系统（控制台）

回声实验室 2026 年秋季 Java 方向招新 · 最终考核项目（项目二）。

模拟高校学期选课：学号登录、课程浏览、选课、退课、个人课表查询；数据落盘，重启后可恢复。

> 本文档目前是**骨架**。标了 `TODO` 的段落由你自己补，第 6 天（README + 演示彩排）完成。

---

## 1. 项目简介

- 纯 Java 控制台程序，无第三方依赖，无 Maven / Gradle，`javac` 直接编译运行。
- 数据保存在项目根目录的 `courses.txt` 与 `students.txt`，纯文本、UTF-8、逗号分隔。
- 预置 20 门课程、50 名学生；首次运行无需任何手工准备。

## 2. 功能清单

| 功能 | 说明 |
| --- | --- |
| 登录 | 学号 `2024001`–`2024050`，无效学号提示重试 |
| 浏览课程 | 按学分降序、同学分按课程编号升序 |
| 选课 | 依次校验「容量未满 → 未重复选课 → 无时间冲突」，三项全过才改数据 |
| 退课 | 仅允许退选本人已选课程，成功后课程人数 −1 |
| 个人课表 | 按周一至周日分组，同一天按开始节次升序 |
| 持久化 | 启动读取、退出保存；文件缺失用预置数据；坏行跳过并提示 |

**时间冲突规则**：格式统一为 `周X第X-X节`，节次范围 1–8；同星期且节次**闭区间**有交集即冲突（周一第 3–4 节与周一第 4–5 节冲突）。

## 3. 架构与类职责

四层 + 一个装配入口，依赖方向单向：`Main → { view, service, repository } → model`，`view → util`。

| 层 | 类 | 职责 |
| --- | --- | --- |
| 装配 | `Main` | 只做装配、主循环、最外层兜底；不含业务逻辑 |
| model | `Weekday` | 星期枚举，自带中文标签与 `parse` |
| model | `TimeSlot` | 星期 + 起止节次，不可变值对象，`overlaps` 判定闭区间相交 |
| model | `Course` | 课程数据，构造器校验编号/学分/容量，`enrolled` 为派生数据 |
| model | `Student` | 学号 + 选中的课程编号集合（只存编号，不存 `Course` 对象） |
| service | `CourseService` | 全部业务校验：登录、浏览排序、选课三校验、退课、课表、启动重算人数 |
| service | `BizException` | 业务拒绝异常，继承 `RuntimeException`，由视图层统一捕获 |
| repository | `CourseRepository` | `courses.txt` 读写 |
| repository | `StudentRepository` | `students.txt` 读写 |
| repository | `PresetData` | 20 门课程 + 50 名学生的预置数据（文件缺失时回退用） |
| view | `ConsoleView` | 菜单、输入提示、表格输出；只调 service，不改数据 |
| util | `InputUtil` | 读整行 → `trim` → 解析 → 失败重试的统一输入口 |
| util | `InputClosedException` | 输入流结束（管道/重定向）时抛出，交给 `Main` 保存退出 |
| util | `TextFiles` | 原子写：先写 `.tmp` 再 `Files.move(REPLACE_EXISTING)` |

**三条不变量**（任何时刻都成立）：

1. 一个学生同一门课只出现一次；同一学生的课之间不能有时间重叠。
2. `Course.enrolled` = 选中该课的学生人数，是派生数据；启动时按 `students.txt` 重算。
3. 课程编号全链路统一大写。

## 4. 目录结构

```text
course-selection/
├── README.md
├── .gitignore
├── courses.txt              # 运行时生成
├── students.txt             # 运行时生成
└── src/
    ├── Main.java
    ├── model/
    │   ├── Weekday.java
    │   ├── TimeSlot.java
    │   ├── Course.java
    │   └── Student.java
    ├── service/
    │   ├── CourseService.java
    │   └── BizException.java
    ├── repository/
    │   ├── CourseRepository.java
    │   ├── StudentRepository.java
    │   └── PresetData.java
    ├── view/
    │   └── ConsoleView.java
    └── util/
        ├── InputUtil.java
        ├── InputClosedException.java
        └── TextFiles.java
```

**包约定**：`src/model`、`src/service`、`src/repository`、`src/view`、`src/util` 各自声明同名 `package`；`Main` 留在默认包，用 `import model.Course;` 引入下游类。

> 依赖方向靠人守：Java 编译器**不会**阻止 `model` 反过来 `import service.*`，所以「model 不依赖任何人、service 不碰 System.out」是纪律而不是语法强制。答辩时说得清这一点，比说「编译器会管」更站得住。

## 5. 运行步骤

**环境**：JDK 17 或 21（本地已验证 `java 21.0.12.1`）。不引入 Maven / JUnit。

在 `course-selection/` 目录下执行：

```powershell
# 编译到 out/，-sourcepath 让 javac 自动带上被引用的类
javac -encoding UTF-8 -d out -sourcepath src src\Main.java

# 运行
java -cp out Main
```

也可以改用 IDEA 打开本目录、把 `src` 标为 Sources Root 后直接运行 `Main`。

**注意（Windows 上真实踩过的坑）**：

- `-encoding UTF-8` 不能省，否则源码里的中文提示语会乱码。
- 用 Windows PowerShell 5.1 的 `Set-Content -Encoding utf8` 改 `.java` 文件会写入 **BOM**，`javac` 报「非法字符 `\ufeff`」。改源码请用 IDEA 或 VS Code（UTF-8 无 BOM）。
- 程序按相对路径读写数据文件，**必须在 `course-selection/` 目录下运行**，否则会在别的目录生成 txt。
- 把输出重定向到文件时（`java -cp out Main > log.txt`），JVM 按控制台代码页（本机 CP936/GBK）写字节，用 UTF-8 编辑器打开会乱码。要么按 GBK 打开，要么加 `-Dstdout.encoding=UTF-8`（已实测有效）。

> 当前 `Main` 还是 Day 1 的**临时自检入口**（验证 `Weekday` / `TimeSlot`），接上 `ConsoleView` 后会被真正的装配入口替换。所以现在跑 `Main` 看到的是 27 条 PASS，不是选课菜单。

## 6. 数据格式

UTF-8、每行一条、逗号分隔、末尾无空行要求。

```text
courses.txt   C01,Java程序设计,3.0,周一第1-2节,45,0
students.txt  2024001,C01,C05
```

- `courses.txt` 字段：`编号,名称,学分,上课时间,最大容量,已选人数`。其中「已选人数」只是上次退出的**快照**，载入时忽略并按学生记录重算。
- `students.txt` 字段：`学号,课程编号...`，允许只有学号（没选课）。
- 课程名称不允许含逗号。

## 7. 演示脚本

`TODO`：按 7 天计划第 6 天固定下来的 10 步顺序填写，每步一句话解说。演示顺序定下后不要临场改。

## 8. 困难与解决

`TODO`：写 2–3 个真实卡住的点。例如：中文列宽不对齐、BOM、人数与列表不一致、原子写。要求写清「现象 → 原因 → 怎么改」。

## 9. 进度

| 天 | 完成 | 卡住 |
| --- | --- | --- |
| Day 0 骨架 | | |
