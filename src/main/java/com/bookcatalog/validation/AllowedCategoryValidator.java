package com.bookcatalog.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.List;

public class AllowedCategoryValidator implements ConstraintValidator<AllowedCategory, String> {

    private static final List<String> ALLOWED_CATEGORIES = List.of("java", "spring", "database", "testing");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return false;
        }
        return ALLOWED_CATEGORIES.contains(value.toLowerCase());
    }
}
