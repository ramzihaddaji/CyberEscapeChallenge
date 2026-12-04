package com.cyberescape.service.validation;

import com.cyberescape.entity.Puzzle;
import com.cyberescape.entity.enums.PuzzleType;
import com.cyberescape.util.TextNormalizer;
import org.springframework.stereotype.Component;

/** Vérifie la valeur décodée (Base64 / Hex). */
@Component
public class EncodingValidator implements PuzzleValidator {

    @Override
    public PuzzleType supportedType() {
        return PuzzleType.ENCODING_DECODE;
    }

    @Override
    public boolean isCorrect(Puzzle puzzle, String answer) {
        return TextNormalizer.normalize(answer).equals(TextNormalizer.normalize(puzzle.getSolution()));
    }
}
