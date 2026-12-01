import java.util.List;
import java.util.Scanner;

import model.Course;
import model.Student;
import repository.PresetData;
import service.CourseService;
import util.InputClosedException;
import util.InputUtil;
import view.ConsoleView;

public class Main {
    public static void main(String[] args) {

        List<Course> courses = PresetData.courses();
        List<Student> students = PresetData.students();

        CourseService service = new CourseService(courses, students, null);
        service.rebuildEnrolled();

        try (Scanner scanner = new Scanner(System.in)) {
            new ConsoleView(service, new InputUtil(scanner)).start();
        } catch (InputClosedException e) {
            System.out.println();
            System.out.println("输入已结束，程序退出。");
        } catch (RuntimeException e) {
            System.out.println("程序异常退出：" + e.getMessage());
        } finally {
            
        }
    }
}
