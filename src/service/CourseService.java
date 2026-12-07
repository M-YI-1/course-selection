package service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import model.Course;
import model.Student;
import model.Weekday;

public class CourseService {
    private final Map<String, Course> courseByCode = new LinkedHashMap<>();
    private final Map<String, Student> studentById = new LinkedHashMap<>();
    private final Runnable onChanged;

    public CourseService(List<Course> courses, List<Student> students, Runnable onChanged) {
        this.onChanged = onChanged;

        for (Course course : courses) {
            if (courseByCode.putIfAbsent(course.getCode(), course) != null) {
                System.out.println("[警告] 课程编号重复，已忽略：" + course.getCode());
            }
        }
        for (Student student : students) {
            if (studentById.putIfAbsent(student.getId(), student) != null) {
                System.out.println("[警告] 学号重复，已忽略：" + student.getId());
            }
        }
    }

    public Student login(String id) {
        return requireStudent(id);
    }

    public void rebuildEnrolled() {
        courseByCode.values().forEach(Course::resetEnrolled);

        for (Student student : studentById.values()) {
            List<Course> chosen = new ArrayList<>();
            for (String code : student.courseCodes()) {
                Course course = courseByCode.get(code);
                if (course == null) {
                    System.out.println("[警告] 学号 " + student.getId() + " 选了不存在的课程 " + code + "，已忽略");
                } else {
                    course.addStudent();
                    chosen.add(course);
                }
            }
            warnConflicts(student, chosen);
        }

        for (Course course : courseByCode.values()) {
            if (course.getEnrolled() > course.getCapacity()) {
                System.out.println("[警告] 课程 " + course.getCode() + "「" + course.getName()
                        + "」已选 " + course.getEnrolled() + " 人，超过容量 " + course.getCapacity()
                        + "，请核对数据文件");
            }
        }
    }

    /** 只提示，不改数据：手工改坏的数据保留原样，交由维护者核对。 */
    private void warnConflicts(Student student, List<Course> chosen) {
        for (int i = 0; i < chosen.size(); i++) {
            for (int j = i + 1; j < chosen.size(); j++) {
                Course a = chosen.get(i);
                Course b = chosen.get(j);
                if (a.getSlot().overlaps(b.getSlot())) {
                    System.out.println("[警告] 学号 " + student.getId() + " 的「" + a.getName() + "」"
                            + a.getSlot() + " 与「" + b.getName() + "」" + b.getSlot()
                            + " 时间冲突，请核对数据文件");
                }
            }
        }
    }

    public List<Course> browse() {
        List<Course> courses = new ArrayList<>(courseByCode.values());
        courses.sort(Comparator.comparingDouble(Course::getCredit).reversed().thenComparing(Course::getCode));
        return courses;
    }

    public void select(String studentId, String courseCode) {
        Student student = requireStudent(studentId);
        Course course = requireCourse(courseCode);

        if (course.isFull()) {
            throw new BizException("「" + course.getName() + "」已满（" + course.getCapacity() + " 人）");
        }
        if (student.hasCourse(course.getCode())) {
            throw new BizException("你已选过「" + course.getName() + "」");
        }

        for (String chosenCode : student.courseCodes()) {
            Course chosen = courseByCode.get(chosenCode);
            if (chosen != null && chosen.getSlot().overlaps(course.getSlot())) {
                throw new BizException("时间冲突：「" + chosen.getName() + "」" + chosen.getSlot()
                        + " 与「" + course.getName() + "」" + course.getSlot());
            }
        }

        student.addCourse(course.getCode());
        course.addStudent();
        notifyChanged();
    }

    public void drop(String studentId, String courseCode) {
        Student student = requireStudent(studentId);
        Course course = requireCourse(courseCode);

        if (!student.hasCourse(course.getCode())) {
            throw new BizException("你未选「" + course.getName() + "」");
        }
        student.removeCourse(course.getCode());
        course.removeStudent();
        notifyChanged();
    }

    public Map<Weekday, List<Course>> timetable(String studentId) {
        Student student = requireStudent(studentId);
        Map<Weekday, List<Course>> table = new EnumMap<>(Weekday.class);
        for (Weekday day : Weekday.values()) {
            table.put(day, new ArrayList<>());
        }

        for (String code : student.courseCodes()) {
            Course course = courseByCode.get(code);
            if (course != null) {
                table.get(course.getSlot().getDay()).add(course);
            }
        }

        for (List<Course> courses : table.values()) {
            courses.sort(Comparator.comparingInt(course -> course.getSlot().getStart()));
        }
        return table;
    }

    private Student requireStudent(String id) {
        String key = id == null ? "" : id.trim();
        Student student = studentById.get(key);
        if (student == null) {
            throw new BizException("学号不存在：" + key + "（有效范围 2024001-2024050）");
        }
        return student;
    }

    private Course requireCourse(String code) {
        String key = code == null ? "" : code.trim().toUpperCase(Locale.ROOT);
        Course course = courseByCode.get(key);
        if (course == null) {
            throw new BizException("课程编号不存在：" + key);
        }
        return course;
    }

    private void notifyChanged() {
        if (onChanged != null) {
            onChanged.run();
        }
    }
}
