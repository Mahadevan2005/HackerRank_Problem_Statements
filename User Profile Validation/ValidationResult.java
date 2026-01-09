package com.example.userprofile.dto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ValidationResult {
    private boolean isValid;
    private List<String> errors;
    private Map<String, Object> normalizedData;

    // Constructor
    public ValidationResult() {
        this.errors = new ArrayList<>();
        this.normalizedData = new HashMap<>();
        this.isValid = true;
    }

    // Getters and Setters
    public boolean isValid() {
        return isValid;
    }

    public void setValid(boolean valid) {
        isValid = valid;
    }

    public List<String> getErrors() {
        return errors;
    }

    public void setErrors(List<String> errors) {
        this.errors = errors;
    }

    public void addError(String error) {
        this.errors.add(error);
        this.isValid = false;
    }

    public Map<String, Object> getNormalizedData() {
        return normalizedData;
    }

    public void setNormalizedData(Map<String, Object> normalizedData) {
        this.normalizedData = normalizedData;
    }

    public void addNormalizedField(String key, Object value) {
        this.normalizedData.put(key, value);
    }
}