package repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import model.Course;
import model.Student;
import model.TimeSlot;

public final class PresetData {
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

    private PresetData() {
    }

    public static List<Course> courses() {
        List<Course> courses = new ArrayList<>(NAMES.length);
        for (int i = 0; i < NAMES.length; i++) {
            int number = i + 1;
            int step = number % 7;
            courses.add(new Course(
                    String.format(Locale.ROOT, "C%02d", number),
                    NAMES[i],
                    1.0 + 0.5 * step,
                    TimeSlot.parse(SLOT_TEXTS[i % SLOT_TEXTS.length]),
                    30 + 5 * step));
        }
        return courses;
    }

    public static List<Student> students() {
        List<Student> students = new ArrayList<>(STUDENT_COUNT);
        for (int i = 1; i <= STUDENT_COUNT; i++) {
            students.add(new Student(String.format(Locale.ROOT, "2024%03d", i)));
        }
        return students;
    }
}
