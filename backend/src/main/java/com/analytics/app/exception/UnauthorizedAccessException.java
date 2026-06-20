package com.analytics.app.exception;

import org.springframework.http.HttpStatus;

public class UnauthorizedAccessException extends BaseAppException {
    public UnauthorizedAccessException(String message) {
        super(HttpStatus.FORBIDDEN, "UNAUTHORIZED_ACCESS", message);
    }
}
