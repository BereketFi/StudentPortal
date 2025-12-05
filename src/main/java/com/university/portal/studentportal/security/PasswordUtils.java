package com.university.portal.studentportal.security;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtils {

    // Verify plain password against stored BCrypt hash
    public static boolean verify(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) return false;
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Optional: hash a password (use for creating new users)
    public static String hash(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
    }

    // Quick main to generate a hash (use from IDE only)
    public static void main(String[] args) {
        System.out.println(hash("admin123")); // change password as needed
    }
}
