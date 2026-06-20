package com.analytics.app.exception;

import org.springframework.http.HttpStatus;

public class InvalidTokenException extends BaseAppException {
    public InvalidTokenException(String message) {
        super(HttpStatus.UNAUTHORIZED, "INVALID_TOKEN", message);
    }
}
