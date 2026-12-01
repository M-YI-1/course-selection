package model;

public enum Weekday {
    MON("周一"), TUE("周二"), WED("周三"), THU("周四"),
    FRI("周五"), SAT("周六"), SUN("周日");

    private final String label ;

    Weekday(String label) {
        this.label = label;
    }

    public String label () {
        return label;
    }


    public static Weekday parse (String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("星期不能为空");
        }

        String t = text.trim() ;


        if (t.startsWith ("星期")) {
            t = t.substring(2);
            if (t.equals("天")) {
                t = "日";
            }
        }else if (t.startsWith ("周")){
            t = t.substring(1);
            if (t.equals("天")) {
                t = "日";
            }
        }

        if (t.isEmpty()){
            throw new IllegalArgumentException("非法星期：" + text);
        }

        Weekday matched = null;
        for (Weekday d : values()) {
            if(d.label.endsWith(t)){

                if (matched != null) {
                    throw new IllegalArgumentException("星期有歧义：" + text);
                }

                matched = d ;
            }

        }

        if (matched == null ) {
            throw new IllegalArgumentException("非法星期：" + text);
        }

        return matched ;

    }

}
