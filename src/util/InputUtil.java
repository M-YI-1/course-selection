package util;

import java.util.Locale;
import java.util.Scanner;

public class InputUtil {
    private final Scanner scanner;

    public InputUtil(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readLine(String prompt) {
        while (true) {
            System.out.println(prompt);
            if (!scanner.hasNextLine()) {
                throw new InputClosedException();
            }

            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("输入不能为空，请重新输入");
        }
    }

    public int readInt(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("请输入数字，例如 0 或 1");
            }
        }
    }

    public String readStudentId(String prompt) {
        while (true) {
            String line = readLine(prompt);
            if (line.matches("\\d{7}")) {
                return line;
            }
            System.out.println("学号应为 7 位数字，例如 2024001");
        }
    }

    public String readCourseCode(String prompt) {
        while (true) {
            String line = readLine(prompt).toUpperCase(Locale.ROOT);
            if (line.matches("[A-Z]\\d{1,2}")) {
                return line;
            }
            System.out.println("课程编号形如 C01");
        }
    }
}
