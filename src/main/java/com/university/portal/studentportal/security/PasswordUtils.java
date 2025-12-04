package com.university.portal.studentportal.security;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtils {

    // Hash a plain password
    public static String hash(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
    }

    // Verify a plain password against a hash
    public static boolean verify(String plainPassword, String hashed) {
        return BCrypt.checkpw(plainPassword, hashed);
    }

    // Quick main to generate and print a hash
    public static void main(String[] args) {
        String pw = "admin123"; // change to your chosen seed password temporarily
        System.out.println("BCrypt hash for '" + pw + "':");
        System.out.println(hash(pw));
    }
}
