package AMC_Customer.util;

import java.util.regex.Pattern;

public final class Validate {
    private Validate() {}

    private static final Pattern EMAIL_RX =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Pattern DIGITS_RX =
            Pattern.compile("^\\d+$");

    private static final Pattern PW_LETTER_RX =
            Pattern.compile(".*[A-Za-z].*");
    private static final Pattern PW_DIGIT_RX  =
            Pattern.compile(".*\\d.*");

    public static boolean notBlank(String s) {
        return s != null && !s.trim().isEmpty();
    }

    public static boolean email(String s) {
        return notBlank(s) && EMAIL_RX.matcher(s.trim()).matches();
    }

    
    public static boolean phone(String s) {
        if (!notBlank(s)) return false;
        String t = s.trim();
        return DIGITS_RX.matcher(t).matches() && t.length() >= 9 && t.length() <= 15;
    }

    
    public static boolean age(String s) {
        if (!DIGITS_RX.matcher(s.trim()).matches()) return false;
        int v = Integer.parseInt(s.trim());
        return v >= 1 && v <= 99;
    }

    
    public static boolean passwordBasic(String s) {
        if (s == null || s.length() < 6) return false;
        return PW_LETTER_RX.matcher(s).matches() && PW_DIGIT_RX.matcher(s).matches();
    }
}
