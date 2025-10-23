package com.emilai.backend.security;

import org.springframework.stereotype.Service;
import java.util.regex.Pattern;
import java.util.List;
import java.util.ArrayList;

@Service
public class InputValidationService {

    // Email validation pattern
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
    );

    // Phone number validation pattern (international format)
    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "^\\+?[1-9]\\d{1,14}$"
    );

    // Name validation pattern (letters, spaces, hyphens, apostrophes)
    private static final Pattern NAME_PATTERN = Pattern.compile(
        "^[a-zA-Z\\s\\-']{1,50}$"
    );

    // Company name validation pattern
    private static final Pattern COMPANY_NAME_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9\\s\\-&.,()]{1,100}$"
    );

    // URL validation pattern
    private static final Pattern URL_PATTERN = Pattern.compile(
        "^(https?://)?([\\da-z\\.-]+)\\.([a-z\\.]{2,6})([/\\w \\.-]*)*/?$"
    );

    // SQL injection patterns to detect
    private static final Pattern[] SQL_INJECTION_PATTERNS = {
        Pattern.compile("(?i).*union.*select.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(?i).*drop.*table.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(?i).*delete.*from.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(?i).*insert.*into.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(?i).*update.*set.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(?i).*or.*1=1.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(?i).*and.*1=1.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(?i).*';.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(?i).*--.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(?i).*;.*", Pattern.CASE_INSENSITIVE)
    };

    // XSS patterns to detect
    private static final Pattern[] XSS_PATTERNS = {
        Pattern.compile("(?i).*<script.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(?i).*javascript:.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(?i).*onload.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(?i).*onerror.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(?i).*onclick.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(?i).*<iframe.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(?i).*<object.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(?i).*<embed.*", Pattern.CASE_INSENSITIVE)
    };

    public ValidationResult validateEmail(String email) {
        ValidationResult result = new ValidationResult();
        
        if (email == null || email.trim().isEmpty()) {
            result.addError("Email is required");
            return result;
        }

        email = email.trim();
        
        if (email.length() > 254) {
            result.addError("Email is too long");
        }

        if (!EMAIL_PATTERN.matcher(email).matches()) {
            result.addError("Invalid email format");
        }

        if (containsMaliciousContent(email)) {
            result.addError("Email contains potentially malicious content");
        }

        return result;
    }

    public ValidationResult validatePassword(String password) {
        ValidationResult result = new ValidationResult();
        
        if (password == null || password.isEmpty()) {
            result.addError("Password is required");
            return result;
        }

        if (password.length() < 8) {
            result.addError("Password must be at least 8 characters long");
        }

        if (password.length() > 128) {
            result.addError("Password is too long");
        }

        if (containsMaliciousContent(password)) {
            result.addError("Password contains potentially malicious content");
        }

        return result;
    }

    public ValidationResult validateName(String name, String fieldName) {
        ValidationResult result = new ValidationResult();
        
        if (name == null || name.trim().isEmpty()) {
            result.addError(fieldName + " is required");
            return result;
        }

        name = name.trim();
        
        if (name.length() < 1) {
            result.addError(fieldName + " is too short");
        }

        if (name.length() > 50) {
            result.addError(fieldName + " is too long");
        }

        if (!NAME_PATTERN.matcher(name).matches()) {
            result.addError(fieldName + " contains invalid characters");
        }

        if (containsMaliciousContent(name)) {
            result.addError(fieldName + " contains potentially malicious content");
        }

        return result;
    }

    public ValidationResult validatePhoneNumber(String phoneNumber) {
        ValidationResult result = new ValidationResult();
        
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            result.addError("Phone number is required");
            return result;
        }

        phoneNumber = phoneNumber.trim();
        
        if (!PHONE_PATTERN.matcher(phoneNumber).matches()) {
            result.addError("Invalid phone number format");
        }

        if (containsMaliciousContent(phoneNumber)) {
            result.addError("Phone number contains potentially malicious content");
        }

        return result;
    }

    public ValidationResult validateCompanyName(String companyName) {
        ValidationResult result = new ValidationResult();
        
        if (companyName == null || companyName.trim().isEmpty()) {
            result.addError("Company name is required");
            return result;
        }

        companyName = companyName.trim();
        
        if (companyName.length() < 1) {
            result.addError("Company name is too short");
        }

        if (companyName.length() > 100) {
            result.addError("Company name is too long");
        }

        if (!COMPANY_NAME_PATTERN.matcher(companyName).matches()) {
            result.addError("Company name contains invalid characters");
        }

        if (containsMaliciousContent(companyName)) {
            result.addError("Company name contains potentially malicious content");
        }

        return result;
    }

    public ValidationResult validateUrl(String url) {
        ValidationResult result = new ValidationResult();
        
        if (url == null || url.trim().isEmpty()) {
            return result; // URL is optional
        }

        url = url.trim();
        
        if (!URL_PATTERN.matcher(url).matches()) {
            result.addError("Invalid URL format");
        }

        if (containsMaliciousContent(url)) {
            result.addError("URL contains potentially malicious content");
        }

        return result;
    }

    public ValidationResult validateText(String text, String fieldName, int maxLength) {
        ValidationResult result = new ValidationResult();
        
        if (text == null || text.trim().isEmpty()) {
            result.addError(fieldName + " is required");
            return result;
        }

        text = text.trim();
        
        if (text.length() > maxLength) {
            result.addError(fieldName + " is too long (max " + maxLength + " characters)");
        }

        if (containsMaliciousContent(text)) {
            result.addError(fieldName + " contains potentially malicious content");
        }

        return result;
    }

    public String sanitizeInput(String input) {
        if (input == null) {
            return null;
        }

        // Remove null bytes
        input = input.replaceAll("\0", "");
        
        // Trim whitespace
        input = input.trim();
        
        // Remove potential script tags
        input = input.replaceAll("(?i)<script[^>]*>.*?</script>", "");
        input = input.replaceAll("(?i)<script[^>]*>", "");
        
        // Remove potential style tags
        input = input.replaceAll("(?i)<style[^>]*>.*?</style>", "");
        input = input.replaceAll("(?i)<style[^>]*>", "");
        
        // Remove potential iframe tags
        input = input.replaceAll("(?i)<iframe[^>]*>.*?</iframe>", "");
        input = input.replaceAll("(?i)<iframe[^>]*>", "");
        
        // Remove potential object tags
        input = input.replaceAll("(?i)<object[^>]*>.*?</object>", "");
        input = input.replaceAll("(?i)<object[^>]*>", "");
        
        // Remove potential embed tags
        input = input.replaceAll("(?i)<embed[^>]*>.*?</embed>", "");
        input = input.replaceAll("(?i)<embed[^>]*>", "");
        
        return input;
    }

    private boolean containsMaliciousContent(String input) {
        if (input == null) {
            return false;
        }

        // Check for SQL injection patterns
        for (Pattern pattern : SQL_INJECTION_PATTERNS) {
            if (pattern.matcher(input).matches()) {
                return true;
            }
        }

        // Check for XSS patterns
        for (Pattern pattern : XSS_PATTERNS) {
            if (pattern.matcher(input).matches()) {
                return true;
            }
        }

        return false;
    }

    public static class ValidationResult {
        private boolean valid = true;
        private List<String> errors = new ArrayList<>();

        public void addError(String error) {
            this.valid = false;
            this.errors.add(error);
        }

        public boolean isValid() {
            return valid;
        }

        public List<String> getErrors() {
            return errors;
        }

        public String getErrorMessage() {
            return String.join("; ", errors);
        }
    }
}
