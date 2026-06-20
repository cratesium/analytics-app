package com.analytics.app.exception;

import org.springframework.http.HttpStatus;

public class InvalidCredentialsException extends BaseAppException {
    public InvalidCredentialsException() {
        super(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Invalid email or password");
    }
}
