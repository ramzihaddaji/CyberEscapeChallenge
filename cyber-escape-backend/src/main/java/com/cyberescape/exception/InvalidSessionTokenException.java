package com.cyberescape.exception;

import org.springframework.http.HttpStatus;

public class InvalidSessionTokenException extends BusinessException {
    public InvalidSessionTokenException() {
        super(HttpStatus.UNAUTHORIZED, "Session ou jeton de session invalide.");
    }
}
