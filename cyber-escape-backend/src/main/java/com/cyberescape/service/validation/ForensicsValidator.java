package com.cyberescape.service.validation;

import com.cyberescape.entity.Puzzle;
import com.cyberescape.entity.enums.PuzzleType;
import com.cyberescape.util.TextNormalizer;
import org.springframework.stereotype.Component;

/** La réponse doit être exactement le compte compromis. */
@Component
public class ForensicsValidator implements PuzzleValidator {

    @Override
    public PuzzleType supportedType() {
        return PuzzleType.DIGITAL_FORENSICS;
    }

    @Override
    public boolean isCorrect(Puzzle puzzle, String answer) {
        return TextNormalizer.normalize(answer).equals(TextNormalizer.normalize(puzzle.getSolution()));
    }
}
