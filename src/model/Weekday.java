package model;

public enum Weekday {
    MON("周一"), TUE("周二"), WED("周三"), THU("周四"),
    FRI("周五"), SAT("周六"), SUN("周日");

    private final String label;

    Weekday(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static Weekday parse(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("星期不能为空");
        }

        String value = text.trim();
        if (value.equals("周天") || value.equals("星期天")) {
            return SUN;
        }
        if (value.startsWith("星期")) {
            value = value.substring(2);
        } else if (value.startsWith("周")) {
            value = value.substring(1);
        }

        for (Weekday weekday : values()) {
            if (value.equals(weekday.label) || value.equals(weekday.label.substring(1))) {
                return weekday;
            }
        }
        throw new IllegalArgumentException("非法星期：" + text);
    }
}
