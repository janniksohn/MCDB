package com.decacagle.validation;

/**
 * Input validation for queries to prevent injection and malformed requests
 */
public class QueryValidator {
    
    public static ValidationResult validateQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return ValidationResult.error("Query cannot be empty");
        }
        
        if (query.length() > 10000) {
            return ValidationResult.error("Query too long (max 10000 characters)");
        }
        
        // Basic SQL injection prevention for the block-based system
        String[] dangerous = {"<script>", "javascript:", "DROP TABLE", "ALTER TABLE", "--", "/*", "*/"};
        String lowerQuery = query.toLowerCase();
        
        for (String danger : dangerous) {
            if (lowerQuery.contains(danger.toLowerCase())) {
                return ValidationResult.error("Query contains potentially dangerous content");
            }
        }
        
        return ValidationResult.success();
    }
    
    public static ValidationResult validateTableName(String tableName) {
        if (tableName == null || tableName.trim().isEmpty()) {
            return ValidationResult.error("Table name cannot be empty");
        }
        
        if (!tableName.matches("^[a-zA-Z][a-zA-Z0-9_]*$")) {
            return ValidationResult.error("Table name must start with letter and contain only letters, numbers, and underscores");
        }
        
        if (tableName.length() > 50) {
            return ValidationResult.error("Table name too long (max 50 characters)");
        }
        
        return ValidationResult.success();
    }
    
    public static class ValidationResult {
        private final boolean valid;
        private final String errorMessage;
        
        private ValidationResult(boolean valid, String errorMessage) {
            this.valid = valid;
            this.errorMessage = errorMessage;
        }
        
        public static ValidationResult success() {
            return new ValidationResult(true, null);
        }
        
        public static ValidationResult error(String message) {
            return new ValidationResult(false, message);
        }
        
        public boolean isValid() { return valid; }
        public String getErrorMessage() { return errorMessage; }
    }
}