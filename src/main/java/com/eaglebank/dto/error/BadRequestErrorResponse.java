package com.eaglebank.dto.error;

import java.util.List;

public record BadRequestErrorResponse(String message, List<FieldError> details) {

    public record FieldError(String field, String message, String type) {
    }
}
