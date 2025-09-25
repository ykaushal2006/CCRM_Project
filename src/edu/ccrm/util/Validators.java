package edu.ccrm.util;

import java.util.Objects;
import java.util.regex.Pattern;

public final class Validators {
    private static final Pattern EMAIL = Pattern.compile("^\\S+@\\S+\\.\\S+$");

    public static void requireNonNull(Object o, String message) {
        if (o == null) throw new IllegalArgumentException(message);
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL.matcher(email).matches();
    }

    public static int parseIntSafe(String s, int defaultVal) {
        try { return Integer.parseInt(s); } catch (Exception ex) { return defaultVal; }
    }
}
