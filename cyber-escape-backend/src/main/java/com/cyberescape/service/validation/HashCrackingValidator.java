package com.cyberescape.service.validation;

import com.cyberescape.entity.Puzzle;
import com.cyberescape.entity.enums.PuzzleType;
import com.cyberescape.util.TextNormalizer;
import org.springframework.stereotype.Component;

/** Vérifie le mot de passe en clair correspondant à l'empreinte. */
@Component
public class HashCrackingValidator implements PuzzleValidator {

    @Override
    public PuzzleType supportedType() {
        return PuzzleType.HASH_CRACKING;
    }

    @Override
    public boolean isCorrect(Puzzle puzzle, String answer) {
        return TextNormalizer.normalize(answer).equals(TextNormalizer.normalize(puzzle.getSolution()));
    }
}
