package repository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

import model.Course;
import model.Student;
import util.TextFiles;

public class Storage {
    private static final Path COURSES = Path.of("courses.txt");
    private static final Path STUDENTS = Path.of("students.txt");

    /** 加载时出错的文件：数据不可信，本次运行不写回，避免覆盖原文件。 */
    private final Set<Path> frozen = new HashSet<>();
    /** 本次运行已经备份过的文件。 */
    private final Set<Path> backedUp = new HashSet<>();
    /** 冻结提示只打印一次，避免每次选课都刷屏。 */
    private boolean freezeWarned;

    public List<Course> loadCourses() {
        return load(COURSES, Course::fromFileLine, PresetData::courses, "20 门课程");
    }

    public List<Student> loadStudents() {
        return load(STUDENTS, Student::fromFileLine, PresetData::students, "50 名学生");
    }

    public void save(List<Course> courses, List<Student> students) {
        if (!frozen.isEmpty()) {
            if (!freezeWarned) {
                freezeWarned = true;
                System.out.println("[严重] 数据文件加载时出错：" + frozen
                        + "，本次运行不写回，所有修改仅本次运行有效。");
            }
            return;
        }
        write(COURSES, courses.stream().map(Course::toFileLine).toList());
        write(STUDENTS, students.stream().map(Student::toFileLine).toList());
    }

    private void write(Path target, List<String> lines) {
        if (!backupOnce(target)) {
            System.out.println("[严重] " + target + " 备份失败，本次不写回，原文件保持不变。");
            return;
        }
        TextFiles.writeLines(target, lines);
    }

    private boolean backupOnce(Path target) {
        if (Files.notExists(target) || !backedUp.add(target)) {
            return true;
        }
        Path backup = target.resolveSibling(target.getFileName() + ".bak");
        try {
            Files.copy(target, backup, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("[提示] 已备份原文件：" + backup);
            return true;
        } catch (IOException e) {
            backedUp.remove(target);
            System.out.println("[警告] 备份 " + target + " 失败：" + e.getMessage());
            return false;
        }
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
            frozen.add(path);
            System.out.println("[警告] 读取 " + path + " 失败，暂用预置 " + presetDescription
                    + "，本次不写回该文件：" + e.getCause().getMessage());
            return presets.get();
        }

        List<T> records = new ArrayList<>();
        int skipped = 0;
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index);
            if (line.isBlank()) {
                continue;
            }
            try {
                records.add(parseLine.apply(line));
            } catch (IllegalArgumentException e) {
                skipped++;
                System.out.println("[警告] " + path + " 第 " + (index + 1)
                        + " 行格式错误，已跳过：" + line);
            }
        }

        if (records.isEmpty()) {
            frozen.add(path);
            System.out.println("[提示] " + path + " 无有效记录，暂用预置 " + presetDescription
                    + "，本次不写回该文件");
            return presets.get();
        }
        if (skipped > 0) {
            System.out.println("[提示] " + path + " 有 " + skipped
                    + " 行被跳过，首次写回前会先备份原文件为 " + path.getFileName() + ".bak");
        }
        return records;
    }
}
