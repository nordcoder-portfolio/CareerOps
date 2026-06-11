package com.careerops.common.error;

public record ApiFieldError(
        String field,
        String message
) {
}
