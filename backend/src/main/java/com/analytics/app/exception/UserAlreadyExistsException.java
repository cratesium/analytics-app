package com.analytics.app.exception;

import org.springframework.http.HttpStatus;

public class UserAlreadyExistsException extends BaseAppException {
    public UserAlreadyExistsException(String email) {
        super(HttpStatus.CONFLICT, "USER_ALREADY_EXISTS", "User with email '" + email + "' already exists");
    }
}
