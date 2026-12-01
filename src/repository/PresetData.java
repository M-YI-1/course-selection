package repository;

import java.util.ArrayList;
import java.util.List;

import model.Course;
import model.Student;
import model.TimeSlot;

public class PresetData {
    private static final int COURSE_COUNT = 20;
    private static final int STUDENT_COUNT = 50;

    private static final String[] NAMES = {
            "Java程序设计", "数据结构", "计算机组成原理", "操作系统", "计算机网络",
            "数据库系统", "软件工程", "算法设计与分析", "离散数学", "线性代数",
            "概率论与数理统计", "大学英语", "编译原理", "面向对象程序设计", "分布式系统",
            "信息安全导论", "人工智能导论", "机器学习基础", "图形学基础", "嵌入式系统"
    };

    private static final String[] SLOT_TEXTS = {
            "周一第1-2节", "周一第3-4节", "周二第1-2节", "周三第5-6节",
            "周三第6-7节", "周四第3-4节", "周五第1-2节", "周五第7-8节"
    };

    private PresetData() { } //禁止new,这只是一个工具类而已。。。。。。。。

    public static List<Course> courses () {
        List<Course> list = new ArrayList<>(COURSE_COUNT);
        for (int i = 1; i <= COURSE_COUNT; i++) {
            int step = i % 7;                                  // 0..6，用它拉开学分和容量
            list.add(new Course(
                    String.format("C%02d", i),                 // C01 .. C20
                    NAMES[i - 1],
                    1.0 + 0.5 * step,                          // 1.0 .. 4.0
                    TimeSlot.parse(SLOT_TEXTS[(i - 1) % SLOT_TEXTS.length]),
                    30 + 5 * step));                           // 30 .. 60
        }
        return list;
    }

    public static List<Student> students() {
        List<Student> list = new ArrayList<>(STUDENT_COUNT);
        for (int i = 1; i <= STUDENT_COUNT; i++) {
            list.add(new Student(String.format("2024%03d", i)));   // 2024001 .. 2024050
        }
        return list;
    }

}
