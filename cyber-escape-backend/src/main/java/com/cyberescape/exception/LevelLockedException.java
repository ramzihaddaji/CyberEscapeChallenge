package com.cyberescape.exception;

import org.springframework.http.HttpStatus;

public class LevelLockedException extends BusinessException {
    public LevelLockedException(int level) {
        super(HttpStatus.FORBIDDEN, "Le niveau " + level + " est verrouillé. Réussissez le niveau précédent.");
    }
}
