package service;

import java.util.*;

import model.Course;
import model.Student;
import model.Weekday;

public class CourseService {

    private final List<Course> courses;
    private final List<Student> students;
    private final Map<String, Course> courseByCode = new HashMap<>();
    private final Map<String, Student> studentById = new HashMap<>();
    private final Runnable onChanged;

    public CourseService(List<Course> courses, List<Student> students, Runnable onChanged) {
        this.courses = courses;
        this.students = students;
        this.onChanged = onChanged;

        for (Course c : courses) {
            // putIfAbsent 返回旧值：非 null 说明编号重复，保留先到的、警告后到的,这一步没有想到
            if (courseByCode.putIfAbsent(c.getCode(), c) != null) {
                System.out.println("[警告] 课程编号重复，已忽略：" + c.getCode());
            }
        }
        for (Student s : students) {
            if (studentById.putIfAbsent(s.getId(), s) != null) {
                System.out.println("[警告] 学号重复，已忽略：" + s.getId());
            }
        }
    }

    public Student login (String id ) {
        return requireStudent(id);
    }

    public void rebuildEnrolled () {
        for (Course c : courses) {
            c.resetEnrolled();
        }

        for (Student s : students) {
            for (String code : s.courseCodes()) {
                Course c = courseByCode.get(code);
                if(c == null) {
                    System.out.println("[警告] 学号 " + s.getId() + " 选了不存在的课程 " + code + "，已忽略");
                    continue;
                }
                c.addStudent();
            }
        }
    }

    public List<Course> browse () {


        List<Course> view = new ArrayList<>(courses);
        view.sort((a,b) -> {
            int byCredit = Double.compare(b.getCredit(), a.getCredit());
            if(byCredit!=0){
                return byCredit;
            }

            return a.getCode().compareTo(b.getCode());
        });

        return view ;
    }

    public void select (String studentId , String courseCode) {
        Student s = requireStudent(studentId);
        Course c = requireCourse(courseCode);

        if(c.isFull()) {
            throw new BizException("「" + c.getName() + "」已满（" + c.getCapacity() + " 人）");
        }

        if(s.hasCourse(c.getCode())) {
            throw new BizException("你已选过「" + c.getName() + "」");
        }

        for (String chosenCode : s.courseCodes()) {
            Course chosen =courseByCode.get(chosenCode);

            if(chosen == null)
                continue;

            if(chosen.getSlot().overlaps(c.getSlot())){
                throw new BizException("时间冲突：「" + chosen.getName() + "」" + chosen.getSlot()
                        + " 与「" + c.getName() + "」" + c.getSlot());
            }
        }
        s.addCourse(c.getCode());
        c.addStudent();

        if(onChanged != null)
            onChanged.run();
    }

    private Student requireStudent(String id) {
        String key = (id == null) ? "" :id.trim();
        Student s = studentById.get(key);

        if(s == null){
            throw new BizException("学号不存在：" + key + "（有效范围 2024001-2024050）");
        }
        return s ;
    }

    private Course requireCourse (String code) {
        String key = (code == null) ? "" : code.trim().toUpperCase(Locale.ROOT);
        Course c = courseByCode.get(key);
        if(c == null){
            throw new BizException("课程编号不存在：" + key);
        }
        return c;
    }

    public void drop (String studentId , String courseCode) {
        Student s = requireStudent(studentId);
        Course c = requireCourse(courseCode);

        if(!s.hasCourse(c.getCode())) {
            throw new BizException("你未选「" + c.getName() + "」");
        }
        s.removeCourse(c.getCode());
        c.removeStudent();

        if(onChanged != null) {
            onChanged.run();
        }
    }

    public Map<Weekday , List<Course>> timetable (String studentId) {
        Student s = requireStudent(studentId);

        Map<Weekday,List<Course>> table = new LinkedHashMap<> ();
        for(Weekday d : Weekday.values()) {
            table.put (d , new ArrayList<> ());
        }

        for (String code : s.courseCodes()) {
            Course c = courseByCode.get(code);

            if(c == null) {
                continue ;
            }

            table.get(c.getSlot().getDay()).add(c);
        }

        for(List<Course> list : table.values()) {
            list.sort((a,b) -> Integer.compare(a.getSlot().getStart(),b.getSlot().getStart()));
        }
        return table ;
    }


}
