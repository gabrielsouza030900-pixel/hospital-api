package com.hospital.hospital_api.exception;

import java.util.List;

public record ApiErrorResponse(String message, List<FieldError> errors) {

    public record FieldError(String field, String message) {
    }
}
