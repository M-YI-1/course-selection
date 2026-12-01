import java.util.List;
import java.util.Scanner;

import model.Course;
import model.Student;
import repository.Storage;
import repository.PresetData;
import service.CourseService;
import util.InputClosedException;
import util.InputUtil;
import view.ConsoleView;

public class Main {
    public static void main(String[] args) {

        Storage storage = new Storage() ;

        List<Course> courses = storage.loadcourses();
        List<Student> students = storage.loadStudents();
//这是什么写法；
        Runnable saveAll = () -> {
            storage.saveCourses(courses);
            storage.saveStudents(students);
        };
        CourseService service = new CourseService(courses, students, saveAll);
        service.rebuildEnrolled();

        try (Scanner scanner = new Scanner(System.in)) {
            new ConsoleView(service, new InputUtil(scanner)).start();
        } catch (InputClosedException e) {
            System.out.println();
            System.out.println("输入已结束，程序退出。");
        } catch (RuntimeException e) {
            System.out.println("程序异常退出：" + e.getMessage());
        } finally {

            try{
                saveAll.run();
            }catch (RuntimeException e){
                System.out.println("[严重] 保存失败，本次修改可能在退出后丢失：" + e.getMessage());
            }
        }
    }
}
