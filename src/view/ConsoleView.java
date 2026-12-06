package view;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import model.Course;
import model.Student;
import model.Weekday;
import service.BizException;
import service.CourseService;
import util.InputUtil;

public class ConsoleView {
    private final CourseService service;
    private final InputUtil input;
    private Student current;

    public ConsoleView(CourseService service, InputUtil input) {
        this.service = service;
        this.input = input;
    }

    public void start() {
        while (true) {
            printMenu();
            int choice = input.readInt("请选择：");
            try {
                switch (choice) {
                    case 1 -> login();
                    case 2 -> browse();
                    case 3 -> select();
                    case 4 -> drop();
                    case 5 -> timetable();
                    case 0 -> {
                        System.out.println("已退出，再见。");
                        return;
                    }
                    default -> System.out.println("请输入 0-5 之间的数字");
                }
            } catch (BizException e) {
                System.out.println("操作失败：" + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("=========== 学生选课系统 ===========");
        System.out.println("  1. 登录");
        System.out.println("  2. 浏览课程");
        System.out.println("  3. 选课");
        System.out.println("  4. 退课");
        System.out.println("  5. 个人课表");
        System.out.println("  0. 退出");
        System.out.println("------------------------------------");
        System.out.println("  当前状态：" + (current == null ? "未登录" : "已登录 " + current.getId()));
        System.out.println("====================================");
    }

    private void login() {
        if (current != null) {
            System.out.println("你已登录为 " + current.getId() + "，无需重复登录");
            return;
        }
        String id = input.readStudentId("请输入学号：");
        current = service.login(id);
        System.out.println("登录成功：" + current.getId());
    }

    private void browse() {
        List<Course> courses = service.browse();

        System.out.println();
        System.out.println("----------- 课程列表（学分降序，同分按编号升序）-----------");
        System.out.println(formatCourseRow("编号", "课程名称", "学分", "上课时间", "容量", "已选"));
        System.out.println("-------------------------------------------------------------------------");

        for (Course course : courses) {
            System.out.println(formatCourseRow(course.getCode(), course.getName(),
                    String.format(Locale.ROOT, "%.1f", course.getCredit()), course.getSlot().toString(),
                    String.valueOf(course.getCapacity()), String.valueOf(course.getEnrolled())));
        }

        System.out.println("共 " + courses.size() + " 门课程");
    }

    private void select() {
        if (!requireLogin()) {
            return;
        }

        String code = input.readCourseCode("请输入课程编号(如C01) ：");
        service.select(current.getId(), code);
        System.out.println("选课成功：" + code + "（当前已选 " + current.courseCodes().size() + " 门）");
    }

    private void drop() {
        if (!requireLogin()) {
            return;
        }

        String code = input.readCourseCode("请输入要退的课程编号(如C01)：");
        service.drop(current.getId(), code);
        System.out.println("退课成功：" + code + "（当前已选 " + current.courseCodes().size() + " 门）");
    }

    private void timetable() {
        if (!requireLogin()) {
            return;
        }

        Map<Weekday, List<Course>> table = service.timetable(current.getId());

        System.out.println();
        System.out.println("----------- 个人课表（" + current.getId() + "）-----------");

        int total = 0;
        for (Map.Entry<Weekday, List<Course>> entry : table.entrySet()) {
            Weekday day = entry.getKey();
            List<Course> courses = entry.getValue();

            if (courses.isEmpty()) {
                System.out.println("  " + day.label() + "：无课程");
                continue;
            }
            for (Course course : courses) {
                System.out.println("  " + day.label()
                        + "：第" + course.getSlot().getStart() + "-" + course.getSlot().getEnd() + "节  "
                        + course.getName() + "（" + course.getCredit() + " 学分）");
            }
            total += courses.size();
        }
        System.out.println("共 " + total + " 门课程");
    }

    private boolean requireLogin() {
        if (current == null) {
            System.out.println("请先登录（菜单 1）");
            return false;
        }
        return true;
    }

    private static String formatCourseRow(String code, String name, String credit,
                                          String slot, String capacity, String enrolled) {
        return pad(code, 8) + pad(name, 24) + pad(credit, 8)
                + pad(slot, 20) + pad(capacity, 8) + enrolled;
    }

    private static String pad(String text, int columns) {
        int width = 0;
        for (int i = 0; i < text.length(); i++) {
            // 常见中日韩字符和全角标点按两列显示。
            width += text.charAt(i) > 0x2E80 ? 2 : 1;
        }
        return text + " ".repeat(Math.max(0, columns - width));
    }
}
