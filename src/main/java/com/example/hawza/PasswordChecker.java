package com.example.hawza;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordChecker {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hashedPassword = "$2a$10$xcZBTSgoRTlVFFAmDpip5O8Mj2YcfTzu2Eo98MA/ZwFP4LHg9CNxW";

        String rawPassword = "Admin"; // أدخل الكلمة التي تريد اختبارها

        boolean isMatch = encoder.matches(rawPassword, hashedPassword);
        System.out.println("Does the password match? " + isMatch);
    }
}
