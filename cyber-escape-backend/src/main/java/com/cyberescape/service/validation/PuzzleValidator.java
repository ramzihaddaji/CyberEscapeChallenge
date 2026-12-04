package com.cyberescape.service.validation;

import com.cyberescape.entity.Puzzle;
import com.cyberescape.entity.enums.PuzzleType;

/** Stratégie de validation. Pour un nouveau type d'énigme : ajouter l'enum + un @Component. */
public interface PuzzleValidator {

    PuzzleType supportedType();

    boolean isCorrect(Puzzle puzzle, String answer);
}
