package repository;

import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

import model.Course;
import model.Student;
import util.TextFiles;

public class Storage {
    private static final Path COURSES = Path.of("courses.txt");
    private static final Path STUDENTS = Path.of("students.txt");

    public List<Course> loadCourses() {
        return load(COURSES, Course::fromFileLine, PresetData::courses, "20 门课程");
    }

    public List<Student> loadStudents() {
        return load(STUDENTS, Student::fromFileLine, PresetData::students, "50 名学生");
    }

    public void save(List<Course> courses, List<Student> students) {
        TextFiles.writeLines(COURSES, courses.stream().map(Course::toFileLine).toList());
        TextFiles.writeLines(STUDENTS, students.stream().map(Student::toFileLine).toList());
    }

    private <T> List<T> load(Path path, Function<String, T> parseLine,
                             Supplier<List<T>> presets, String presetDescription) {
        if (Files.notExists(path)) {
            System.out.println("[提示] 未找到 " + path + "，使用预置 " + presetDescription);
            return presets.get();
        }

        List<String> lines;
        try {
            lines = TextFiles.readLines(path);
        } catch (UncheckedIOException e) {
            System.out.println("[警告] 读取 " + path + " 失败，使用预置 "
                    + presetDescription + "：" + e.getCause().getMessage());
            return presets.get();
        }

        List<T> records = new ArrayList<>();
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index);
            if (line.isBlank()) {
                continue;
            }
            try {
                records.add(parseLine.apply(line));
            } catch (IllegalArgumentException e) {
                System.out.println("[警告] " + path + " 第 " + (index + 1)
                        + " 行格式错误，已跳过：" + line);
            }
        }

        if (records.isEmpty()) {
            System.out.println("[提示] " + path + " 无有效记录，使用预置 " + presetDescription);
            return presets.get();
        }
        return records;
    }
}
