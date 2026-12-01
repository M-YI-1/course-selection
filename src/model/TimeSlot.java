package model;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TimeSlot {

    private static final Pattern TEXT = Pattern.compile ("^周([一二三四五六日])第(\\d{1,2})-(\\d{1,2})节$");

    private final Weekday day;
    private final int start ;
    private final int end ;

    public TimeSlot (Weekday day , int start , int end) {
        if (day == null) {
            throw new IllegalArgumentException("星期不能为空");
        }

        if(start < 1 || end > 8 || start > end ) {
            throw new IllegalArgumentException("非法时间：" + start + "-" + end);
        }

        this.day = day;
        this.start = start;
        this.end = end;
    }

    public Weekday getDay() {
        return day;
    }

    public int getStart() {
        return start;
    }

    public int getEnd() {
        return end;
    }

    public boolean overlaps (TimeSlot other) {
        if (other == null) {
            throw new IllegalArgumentException("对比时间不能为空");
        }

        return this.day == other.day
                &&this.start <= other.end
                && other.start <= this.end;
    }

    @Override
    public String toString() {
        return day.label() + "第" + start + "-" + end + "节";
    }

    public static TimeSlot parse (String text) {
        if(text == null) {
            throw new IllegalArgumentException("时间文本不能为空");
        }

        Matcher m = TEXT.matcher(text.trim());

        if(!m.matches()) {
            throw new IllegalArgumentException("时间格式应为「周一第1-2节」：" + text);
        }

        return new TimeSlot(Weekday.parse(m.group(1)),
                Integer.parseInt(m.group(2)),
                Integer.parseInt(m.group(3)));
    }
}
