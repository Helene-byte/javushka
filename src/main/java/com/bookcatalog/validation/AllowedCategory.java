package com.bookcatalog.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = AllowedCategoryValidator.class)
public @interface AllowedCategory {
    String message() default "must be one of : java, spring, database, testing";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
