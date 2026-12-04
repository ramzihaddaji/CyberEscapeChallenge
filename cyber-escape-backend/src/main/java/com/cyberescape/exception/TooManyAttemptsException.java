package com.cyberescape.exception;

import org.springframework.http.HttpStatus;

public class TooManyAttemptsException extends BusinessException {
    public TooManyAttemptsException() {
        super(HttpStatus.TOO_MANY_REQUESTS, "Nombre maximal de tentatives atteint pour cette énigme.");
    }
}
