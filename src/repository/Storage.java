package repository;

import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import model.Course;
import model.Student;
import util.TextFiles;

public class Storage {
    private static final Path COURSES = Path.of("courses.txt");
    private static final Path STUDENTS = Path.of("students.txt");

    public List<Course> loadcourses () {
        if(Files.notExists(COURSES)){
            System.out.println("[提示] 未找到 courses.txt，使用预置 20 门课程");
            return PresetData.courses();
        }
//为什么你是没有new
        List <String> lines;
        try {
            lines = TextFiles.readLines(COURSES);
        }catch(UncheckedIOException e) {
            System.out.println("[警告] 读取 courses.txt 失败，改用预置课程：" + e.getCause().getMessage());
            return PresetData.courses();
        }
//为什么你new了
        List<Course> list = new ArrayList<> ();

        //你又是干什么的，怎么不用增强for了
        for (int i = 0 ; i < lines.size() ; i++){

            String line = lines.get(i);

            if(line.isBlank()) {
                continue ;
            }
            int lineNo = i + 1;

            try {
                list.add(Course.fromFileLine(line));
            }catch (RuntimeException e){
                System.out.println("[警告] courses.txt 第 " + lineNo + " 行格式错误，已跳过：" + line);
            }


        }

        if(list.isEmpty()) {
            System.out.println("[提示] courses.txt 无有效记录，使用预置 20 门课程");
            return PresetData.courses();
        }

        return list;
    }

    public List<Student> loadStudents() {

        if (Files.notExists(STUDENTS)) {
            System.out.println("[提示] 未找到 students.txt，使用预置 50 名学生");
            return PresetData.students();
        }

        List<String> lines;
        try {
            lines = TextFiles.readLines(STUDENTS);
        } catch (UncheckedIOException e) {
            System.out.println("[警告] 读取 students.txt 失败，改用预置学生：" + e.getCause().getMessage());
            return PresetData.students();
        }

        List<Student> list = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }
            int lineNo = i + 1;
            try {
                list.add(Student.fromFileLine(line));
            } catch (RuntimeException e) {
                System.out.println("[警告] students.txt 第 " + lineNo + " 行格式错误，已跳过：" + line);
            }
        }

        if (list.isEmpty()) {
            System.out.println("[提示] students.txt 无有效记录，使用预置 50 名学生");
            return PresetData.students();
        }
        return list;
    }

    public void saveCourses (List <Course> courses) {
        List <String> lines = new ArrayList<> (courses.size());
        for (Course c : courses) {
            lines.add(c.toFileLine());
        }
        TextFiles.writeLines(COURSES, lines);
    }

    public void saveStudents(List<Student> students) {
        List<String> lines = new ArrayList<>(students.size());
        for (Student s : students) {
            lines.add(s.toFileLine());
        }
        TextFiles.writeLines(STUDENTS, lines);
    }
}
