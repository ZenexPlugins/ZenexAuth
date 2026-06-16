package com.zenex.auth.utils;

import com.zenex.auth.ZenexAuth;
import java.util.List;

public class PasswordValidator {
    
    private final ZenexAuth plugin;
    
    public PasswordValidator(ZenexAuth plugin) {
        this.plugin = plugin;
    }
    
    public ValidationResult validate(String password) {
        int min = plugin.getConfig().getInt("password-protection.min-length", 6);
        int max = plugin.getConfig().getInt("password-protection.max-length", 32);
        boolean requireDigits = plugin.getConfig().getBoolean("password-protection.require-digits", true);
        boolean requireUppercase = plugin.getConfig().getBoolean("password-protection.require-uppercase", true);
        List<String> blacklist = plugin.getConfig().getStringList("password-protection.blacklisted-passwords");
        
        // Проверка длины
        if (password.length() < min) {
            return new ValidationResult(false, "register-password-short", String.valueOf(min));
        }
        
        if (password.length() > max) {
            return new ValidationResult(false, "register-password-long", String.valueOf(max));
        }
        
        // Проверка на цифры
        if (requireDigits && !password.matches(".*\\d.*")) {
            return new ValidationResult(false, "register-password-no-digit", null);
        }
        
        // Проверка на заглавные буквы
        if (requireUppercase && !password.matches(".*[A-Z].*")) {
            return new ValidationResult(false, "register-password-no-uppercase", null);
        }
        
        // Проверка на чёрный список
        if (blacklist.contains(password.toLowerCase())) {
            return new ValidationResult(false, "register-password-blacklisted", null);
        }
        
        return new ValidationResult(true, null, null);
    }
    
    public static class ValidationResult {
        private final boolean valid;
        private final String key;
        private final String value;
        
        public ValidationResult(boolean valid, String key, String value) {
            this.valid = valid;
            this.key = key;
            this.value = value;
        }
        
        public boolean isValid() { return valid; }
        public String getKey() { return key; }
        public String getValue() { return value; }
    }
}

