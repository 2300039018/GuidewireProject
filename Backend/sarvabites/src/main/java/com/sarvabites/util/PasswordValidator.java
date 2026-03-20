package com.sarvabites.util;

public class PasswordValidator {

    public static boolean isValid(String password) {
        return password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{6,15}$");
    }
}