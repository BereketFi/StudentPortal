package com.university.portal.studentportal.utils;

import java.util.regex.Pattern;

public final class ValidationUtil {

    private ValidationUtil() {}

    // Simplified email regex - good for basic validation
    private static final Pattern EMAIL = Pattern.compile(
            "^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$",
            Pattern.CASE_INSENSITIVE);

    // Phone: digits, spaces, dashes, parentheses and optional leading +
    private static final Pattern PHONE = Pattern.compile("^[+]?([0-9\\-()\\s]){6,}$");

    public static boolean isEmail(String s) {
        if (s == null) return false;
        return EMAIL.matcher(s.trim()).matches();
    }

    public static boolean isPhone(String s) {
        if (s == null) return false;
        return PHONE.matcher(s.trim()).matches();
    }

    public static boolean isInteger(String s) {
        if (s == null) return false;
        try {
            Integer.parseInt(s.trim());
            return true;
        } catch (NumberFormatException ex) {
            return false;
        }
    }
}
