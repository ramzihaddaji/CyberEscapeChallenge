package com.cyberescape.service.validation;

import com.cyberescape.entity.Puzzle;
import com.cyberescape.entity.enums.PuzzleType;
import com.cyberescape.util.TextNormalizer;
import org.springframework.stereotype.Component;

/** Vérifie le domaine réel identifié dans les en-têtes SMTP. */
@Component
public class PhishingValidator implements PuzzleValidator {

    @Override
    public PuzzleType supportedType() {
        return PuzzleType.PHISHING_ANALYSIS;
    }

    @Override
    public boolean isCorrect(Puzzle puzzle, String answer) {
        String normalized = TextNormalizer.normalize(answer);
        if (normalized.startsWith("@")) {
            normalized = normalized.substring(1);
        }
        return normalized.equals(TextNormalizer.normalize(puzzle.getSolution()));
    }
}
