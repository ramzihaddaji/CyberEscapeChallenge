package com.cyberescape.service.validation;

import com.cyberescape.entity.Puzzle;
import com.cyberescape.entity.enums.PuzzleType;
import com.cyberescape.util.TextNormalizer;
import org.springframework.stereotype.Component;

/** Compare le texte déchiffré par le joueur au clair attendu (casse, accents et espaces ignorés). */
@Component
public class CaesarValidator implements PuzzleValidator {

    @Override
    public PuzzleType supportedType() {
        return PuzzleType.CAESAR_CIPHER;
    }

    @Override
    public boolean isCorrect(Puzzle puzzle, String answer) {
        return TextNormalizer.normalizeLettersOnly(answer)
                .equals(TextNormalizer.normalizeLettersOnly(puzzle.getSolution()));
    }
}
