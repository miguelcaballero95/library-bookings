package com.miguel.librarybookings.validation;

import java.lang.reflect.Field;

import com.miguel.librarybookings.exception.ValidationException;

public class Validator {
    public static void validate(Object object) {
        Class<?> type = object.getClass();

        for (Field field : type.getDeclaredFields()) {
            if (field.isAnnotationPresent(NotBlank.class)) {
                NotBlank rule = field.getAnnotation(NotBlank.class);
                String msg = rule.message();
                field.setAccessible(true);
                Object value;

                try {
                    value = field.get(object);
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException("Cannot read field " + field.getName(), e);
                }

                if (value == null || (value instanceof String s && s.isBlank())) {
                    throw new ValidationException(field.getName() + " " + msg);
                }
            }
        }
    }
}
