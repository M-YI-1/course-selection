package model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

public class Student {
    private final String id;
    private final Set<String> courseCodes = new LinkedHashSet<>();

    public Student(String id) {
        if (id == null || !id.matches("\\d{7}")) {
            throw new IllegalArgumentException("学号必须是 7 位数字：" + id);
        }
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public boolean hasCourse(String code) {
        return courseCodes.contains(code.toUpperCase(Locale.ROOT));
    }

    public void addCourse(String code) {
        courseCodes.add(code.toUpperCase(Locale.ROOT));
    }

    public void removeCourse(String code) {
        courseCodes.remove(code.toUpperCase(Locale.ROOT));
    }

    public Set<String> courseCodes() {
        return Collections.unmodifiableSet(courseCodes);
    }

    public String toFileLine() {
        return courseCodes.isEmpty() ? id : id + "," + String.join(",", courseCodes);
    }

    public static Student fromFileLine(String line) {
        String[] fields = line.split(",", -1);
        Student student = new Student(fields[0].trim());
        for (int i = 1; i < fields.length; i++) {
            String code = fields[i].trim();
            if (!code.isEmpty()) {
                student.addCourse(code);
            }
        }
        return student;
    }
}
