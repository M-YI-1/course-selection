package model;

import java.util.Locale;
import java.util.Objects;

public class Course {
    private final String code;
    private final String name;
    private final double credit;
    private final TimeSlot slot;
    private final int capacity;
    private int enrolled;

    public Course(String code, String name, double credit, TimeSlot slot, int capacity) {
        if (code == null || !code.trim().matches("[A-Za-z]\\d{1,2}")) {
            throw new IllegalArgumentException("课程编号格式应为 C01：" + code);
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("课程名称不能为空");
        }
        if (!(credit >= 1.0 && credit <= 4.0) || Math.abs(credit * 2 - Math.round(credit * 2)) > 1e-9) {
            throw new IllegalArgumentException("学分必须是 1.0-4.0、步进 0.5：" + credit);
        }
        if (capacity < 30 || capacity > 60) {
            throw new IllegalArgumentException("课程容量必须是 30-60：" + capacity);
        }

        this.code = code.trim().toUpperCase(Locale.ROOT);
        this.name = name.trim();
        this.credit = credit;
        this.slot = Objects.requireNonNull(slot, "上课时间不能为空");
        this.capacity = capacity;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public double getCredit() {
        return credit;
    }

    public TimeSlot getSlot() {
        return slot;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getEnrolled() {
        return enrolled;
    }

    public boolean isFull() {
        return enrolled >= capacity;
    }

    public void addStudent() {
        enrolled++;
    }

    public void removeStudent() {
        if (enrolled > 0) {
            enrolled--;
        }
    }

    public void resetEnrolled() {
        enrolled = 0;
    }

    public String toFileLine() {
        return String.join(",", code, name, String.format(Locale.ROOT, "%.1f", credit),
                slot.toString(), String.valueOf(capacity), String.valueOf(enrolled));
    }

    public static Course fromFileLine(String line) {
        String[] fields = line.split(",", -1);
        if (fields.length != 6) {
            throw new IllegalArgumentException("字段数应为 6，实际 " + fields.length);
        }
        return new Course(fields[0], fields[1], Double.parseDouble(fields[2].trim()),
                TimeSlot.parse(fields[3]), Integer.parseInt(fields[4].trim()));
    }
}
