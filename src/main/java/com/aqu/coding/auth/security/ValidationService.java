package com.aqu.coding.auth.security;

import com.aqu.coding.auth.service.AuthException;
import java.util.Arrays;
import java.util.regex.Pattern;

public final class ValidationService {
    private static final Pattern ID = Pattern.compile("[A-Za-z0-9][A-Za-z0-9-]{4,19}");
    private static final Pattern NAME = Pattern.compile("[\\p{L}][\\p{L}\\p{M} .'-]{1,79}");
    private ValidationService() { }

    public static String universityId(String raw) {
        String value = raw == null ? "" : raw.strip();
        if (!ID.matcher(value).matches())
            throw new AuthException("University ID must be 5–20 letters, numbers, or hyphens.");
        return value.toUpperCase(java.util.Locale.ROOT);
    }

    public static String fullName(String raw) {
        String value = raw == null ? "" : raw.strip().replaceAll("\\s+", " ");
        if (!NAME.matcher(value).matches() || !value.contains(" "))
            throw new AuthException("Enter your full name (first and last name).");
        return value;
    }

    public static void password(char[] value) {
        if (value == null || value.length < 8 || value.length > 128)
            throw new AuthException("Password must be between 8 and 128 characters.");
        boolean letter = false, digit = false;
        for (char c : value) {
            if (Character.isLetter(c)) letter = true;
            if (Character.isDigit(c)) digit = true;
        }
        if (!letter || !digit) throw new AuthException("Use at least one letter and one number in your password.");
    }

    public static void passwordConfirmation(char[] password, char[] confirmation) {
        if (!Arrays.equals(password, confirmation))
            throw new AuthException("Passwords don't match. Please try again.");
    }
}
