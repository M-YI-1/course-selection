import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

import model.Course;
import model.Student;
import model.TimeSlot;
import repository.PresetData;
import service.BizException;
import service.CourseService;

public class SelfCheck {
    private static int passed = 0;
    private static int failed = 0;
    public static void main(String[] args) {

        List<Course> courses = PresetData.courses();
        List<Student> students = PresetData.students();

        section("1) 预置数据规格：20 门课 / 50 名学生");
        eq("课程数", 20, courses.size());
        eq("学生数", 50, students.size());
        eq("首个学号", "2024001", students.get(0).getId());
        eq("末个学号", "2024050", students.get(49).getId());

        Set<String> codes = new HashSet<>();     // 用 Set 查重：放进去数量没变就说明不重复
        List<String> bad = new ArrayList<>();    // 收集所有违规项，最后一次性断言
        for (Course c : courses) {
            codes.add(c.getCode());
            // 学分必须 1.0-4.0 且 0.5 步进：乘 2 之后是整数
            boolean creditOk = c.getCredit() >= 1.0 && c.getCredit() <= 4.0
                    && Math.abs(c.getCredit() * 2 - Math.round(c.getCredit() * 2)) < 1e-9;
            boolean capOk = c.getCapacity() >= 30 && c.getCapacity() <= 60;
            if (!creditOk) { bad.add(c.getCode() + " 学分 " + c.getCredit()); }
            if (!capOk) { bad.add(c.getCode() + " 容量 " + c.getCapacity()); }
            if (c.getEnrolled() != 0) { bad.add(c.getCode() + " 初始人数 " + c.getEnrolled()); }
        }
        eq("课程编号唯一", 20, codes.size());
        eq("学分/容量/初始人数全部合规", 0, bad.size());
        for (String b : bad) {
            System.out.println("      ! " + b);     // 失败时把具体哪门课打出来
        }

        section("2) 落盘格式往返（纯内存，不碰磁盘）");
        Course c0 = new Course("c01", "测试课", 2.5, TimeSlot.parse("周一第3-4节"), 45);
        Course cBack = Course.fromFileLine(c0.toFileLine());
        eq("Course 往返 编号（小写输入被归一成大写）", "C01", cBack.getCode());
        eq("Course 往返 学分", 2.5, cBack.getCredit());
        eq("Course 往返 时间", "周一第3-4节", cBack.getSlot().toString());

        Student s0 = new Student("2024001");
        s0.addCourse("c05");
        Student sBack = Student.fromFileLine(s0.toFileLine());
        eq("Student 往返 课程数", 1, sBack.courseCodes().size());
        eq("Student 往返 编号大写", true, sBack.hasCourse("C05"));
        eq("没选课只写学号", "2024002", new Student("2024002").toFileLine());

        // 关键设计：不是直接改计数，而是让 30 个真实学生真的走 select()，
        // 这样连"选课路径本身有没有问题"一起测了
        section("3) 满员：30 名学生真的把这门课选满");

        Course c07 = find(courses, "C07");
        if (c07 == null) {
            System.out.println("  [FAIL] 预置数据里找不到 C07");
            System.exit(1);                     // 数据都没了，后面的断言没意义
        }
        eq("C07 容量", 30, c07.getCapacity());

        CourseService service = new CourseService(courses, students, null);

        service.rebuildEnrolled();

        int filled = 0;
        String failMsg = null;
        try {
            for (int i = 1; i <= 30; i++) {
                service.select(String.format(Locale.ROOT, "2024%03d", i), "C07");
                filled++;
            }
        } catch (RuntimeException e) {
            failMsg = e.getMessage();           // 中途炸了也记录，不直接崩
        }
        eq("30 名学生依次选课全部成功", 30, filled);
        if (failMsg != null) {
            System.out.println("      ! 第 " + (filled + 1) + " 次失败：" + failMsg);
        }
        eq("C07 已选人数", 30, c07.getEnrolled());
        eq("C07 isFull()", true, c07.isFull());
        expectBiz("第 31 名学生选课应被拒", "已满", () -> service.select("2024031", "C07"));

        section("4) 重复选课");
        // 必须用一门"没满"的课来测重复，否则会被容量校验先拦住 —— 见 4b
        expectOk("2024001 选 C01 成功", () -> service.select("2024001", "C01"));
        expectBiz("2024001 再选 C01 应被拒", "已选过", () -> service.select("2024001", "C01"));

        // 4b 边界说明：C07 此刻已满，而 2024001 也确实选了它。
        // 考核标准原文是"依次校验容量未满、未重复选课、与个人已选课程无时间冲突"，
        // 顺序是先容量后重复，所以这里先命中"已满"。
        expectBiz("已满的课重复选：规格顺序下先报容量", "已满",
                () -> service.select("2024001", "C07"));

        section("5) 时间冲突，且提示要说清是哪两门");
        // 2024002 此时已有 C07（周五1-2），再加 C04（周三5-6）不冲突
        expectOk("2024002 选 C04（周三5-6）成功", () -> service.select("2024002", "C04"));

        String conflictMsg = null;
        try {
            service.select("2024002", "C05");
        } catch (BizException e) {
            conflictMsg = e.getMessage();
        }
        check("2024002 选 C05（周三6-7）被拒绝", conflictMsg != null);
        check("冲突提示说出两门课名", conflictMsg != null
                && conflictMsg.contains("操作系统") && conflictMsg.contains("计算机网络"));
        check("冲突提示带上两段具体时间", conflictMsg != null
                && conflictMsg.contains("周三第5-6节") && conflictMsg.contains("周三第6-7节"));
        if (conflictMsg != null) {
            System.out.println("      提示：" + conflictMsg);
        }

        section("6) 编号大小写不敏感");
        expectOk("2024033 用大写 C01 选课成功", () -> service.select("2024033", "C01"));
        Student s33 = findStudent(students, "2024033");
        eq("选完后 hasCourse(\"C01\")", true, s33 != null && s33.hasCourse("C01"));
        eq("用小写查 hasCourse(\"c01\")", true, s33 != null && s33.hasCourse("c01"));

        section("7) 退课");
        expectBiz("退一门没选的课应被拒", "未选", () -> service.drop("2024034", "C01"));
        Course c01 = find(courses, "C01");
        int before = c01.getEnrolled();
        expectOk("2024033 用小写 c01 退课成功", () -> service.drop("2024033", "c01"));
        eq("C01 人数 -1", before - 1, c01.getEnrolled());
        eq("退课后个人列表里没了", false, s33.hasCourse("C01"));
        expectBiz("重复退课应被拒", "未选", () -> service.drop("2024033", "C01"));

        section("8) 一致性重算：脏人数能自愈");
        for (int i = 0; i < 5; i++) {
            c07.addStudent();                   // 人为制造脏数据，模拟"文件里人数虚高"
        }
        eq("人为把 C07 弄脏成 35", 35, c07.getEnrolled());
        service.rebuildEnrolled();              // 以学生记录为准重算
        eq("rebuild 后自愈回 30", 30, c07.getEnrolled());

        section("9) 坏行必须被解析层挡住");
        expectIllegal("整行乱码", () -> Course.fromFileLine("这一行是乱码"));
        expectIllegal("字段数不足", () -> Course.fromFileLine("C99,某课,2.0"));
        expectIllegal("学分不是数字", () -> Course.fromFileLine("C99,某课,abc,周一第1-2节,40,0"));
        expectIllegal("学分为 NaN", () -> Course.fromFileLine("C99,某课,NaN,周一第1-2节,40,0"));
        expectIllegal("学号不足 7 位", () -> Student.fromFileLine("202400"));

        System.out.println();
        System.out.println("======== 结果：PASS " + passed + " / FAIL " + failed + " ========");
        if (failed > 0) {
            System.out.println(">>> 有失败项，先修再继续");
            System.exit(1);                     // 退出码 1：让外部脚本也能判断成功失败
        }
        System.out.println(">>> 全绿");
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("--- " + title + " ---");
    }

    private static void check(String what, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("  [PASS] " + what);
        } else {
            failed++;
            System.out.println("  [FAIL] " + what);
        }
    }

    private static void eq(String what, Object expected, Object actual) {
        boolean equal = Objects.equals(expected, actual);
        String detail = equal ? " = " + actual : " 期望 " + expected + "，实际 " + actual;
        check(what + detail, equal);
    }

    private static void expectOk(String what, Runnable action) {
        try {
            action.run();
            check(what, true);
        } catch (RuntimeException e) {
            check(what + " 抛异常：" + e.getMessage(), false);
        }
    }

    private static void expectBiz(String what, String keyword, Runnable action) {
        try {
            action.run();
            check(what + " 期望抛异常，实际没有抛", false);
        } catch (BizException e) {
            String message = Objects.toString(e.getMessage(), "");
            if (message.contains(keyword)) {
                check(what + " → " + message, true);
            } else {
                check(what + " 拒绝理由不对，期望含「" + keyword + "」，实际：" + message, false);
            }
        } catch (RuntimeException e) {
            check(what + " 抛了非业务异常：" + e, false);
        }
    }

    private static void expectIllegal(String what, Runnable action) {
        try {
            action.run();
            check(what + " 期望抛异常，实际没有抛", false);
        } catch (IllegalArgumentException e) {
            check(what + " → " + e.getMessage(), true);
        } catch (RuntimeException e) {
            check(what + " 抛的异常类型不对：" + e.getClass().getSimpleName(), false);
        }
    }

    private static Course find(List<Course> list, String code) {
        for (Course c : list) {
            if (c.getCode().equals(code)) {
                return c;
            }
        }
        return null;
    }

    private static Student findStudent(List<Student> list, String id) {
        for (Student s : list) {
            if (s.getId().equals(id)) {
                return s;
            }
        }
        return null;
    }
}
