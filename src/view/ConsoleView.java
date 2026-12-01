package view;

import model.Course;
import model.Student;
import service.BizException;
import service.CourseService;
import util.InputUtil;
import java.util.Map;
import model.Weekday;

import java.util.List;

public class ConsoleView {

    private final CourseService service;
    private final InputUtil input;
    private Student current;

    public ConsoleView(CourseService service, InputUtil input) {
        this.service = service;
        this.input = input;
    }

    public void start () {
        boolean running = true;

        while (running) {
            printMenu() ;
            int choice = input.readInt("请选择：");
            try {
                switch (choice) {
                    case 1 -> login();
                    case 2 -> browse();
                    case 3 -> select();
                    case 4 -> drop();
                    case 5 -> timetable();
                    case 0 -> running = false;
                    default -> System.out.println("请输入 0-5 之间的数字");
                }
            } catch (BizException e) {

                System.out.println("操作失败：" + e.getMessage());
            }
        }
        System.out.println("已退出，再见。");

    }

    private void printMenu () {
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

    private void login () {
        if(current != null) {
            System.out.println("你已登录为 " + current.getId() + "，无需重复登录");
            return;
        }
        String id = input.readStudentId("请输入学号：");
        current = service.login(id);
        System.out.println("登录成功：" + current.getId());
    }

    private void browse() {
        List<Course> list = service.browse();

        System.out.println();
        System.out.println("----------- 课程列表（学分降序，同分按编号升序）-----------");


        System.out.printf("%-6s %-16s %-6s %-16s %-6s %-6s%n",
                "编号", "课程名称", "学分", "上课时间", "容量", "已选");

        for (Course c : list) {
            System.out.printf("%-6s %-16s %-6.1f %-16s %-6d %-6d%n",
                    c.getCode(), c.getName(), c.getCredit(), c.getSlot(),
                    c.getCapacity(), c.getEnrolled());
        }
        System.out.println("共 " + list.size() + " 门课程");
    }

    private void select () {
        if (!requireLogin()) {
            return ;
        }

        String code = input.readCourseCode("请输入课程编号(如C01) ：");

        service.select(current.getId() ,code);
        System.out.println("选课成功：" + code + "（当前已选 " + current.courseCodes().size() + " 门）");
    }

    private boolean requireLogin() {
        if (current == null) {
            System.out.println("请先登录（菜单 1）");
            return false;
        }
        return true;
    }

    private void drop () {

        if (!requireLogin()) {
            return;
        }

        String code = input.readCourseCode("请输入要退的课程编号(如C01)：");
        service.drop(current.getId(), code);
        System.out.println("退课成功：" + code + "（当前已选 " + current.courseCodes().size() + " 门）");
    }

    private void timetable () {
        if(!requireLogin()){
            return ;
        }

        Map<Weekday, List<Course>> table = service.timetable(current.getId());

        System.out.println();
        System.out.println("----------- 个人课表（" + current.getId() + "）-----------");

        int total = 0 ;

        for (Map.Entry<Weekday, List<Course>> entry : table.entrySet()) {

            Weekday day = entry.getKey();
            List<Course> list = entry.getValue();

            if(list.isEmpty()) {
                System.out.println("  " + day.label() + "：无课程");
                continue;
            }

            for(Course c : list) {
                System.out.println("  " + day.label()
                        + "：第" + c.getSlot().getStart() + "-" + c.getSlot().getEnd() + "节  "
                        + c.getName() + "（" + c.getCredit() + " 学分）");
            }
            total += list.size();
        }
        System.out.println("共 " + total + " 门课程");
    }
}
