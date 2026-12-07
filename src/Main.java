import java.util.List;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicBoolean;

import model.Course;
import model.Student;
import repository.Storage;
import service.CourseService;
import util.InputClosedException;
import util.InputUtil;
import view.ConsoleView;

public class Main {
    public static void main(String[] args) {
        Storage storage = new Storage();
        List<Course> courses = storage.loadCourses();
        List<Student> students = storage.loadStudents();

        AtomicBoolean changed = new AtomicBoolean(false);
        Runnable save = () -> {
            changed.set(true);
            storage.save(courses, students);
        };

        CourseService service = new CourseService(courses, students, save);
        service.rebuildEnrolled();

        try (Scanner scanner = new Scanner(System.in)) {
            new ConsoleView(service, new InputUtil(scanner)).start();
        } catch (InputClosedException e) {
            System.out.println();
            System.out.println("输入已结束，程序退出。");
        } catch (RuntimeException e) {
            System.out.println("程序异常退出：" + e.getMessage());
        } finally {
            if (!changed.get()) {
                System.out.println("[提示] 本次运行没有修改数据，未写回数据文件。");
            } else {
                try {
                    storage.save(courses, students);
                } catch (RuntimeException e) {
                    System.out.println("[严重] 保存失败，本次修改可能在退出后丢失：" + e.getMessage());
                }
            }
        }
    }
}
