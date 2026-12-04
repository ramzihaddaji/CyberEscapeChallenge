package com.cyberescape.service.validation;

import com.cyberescape.entity.Puzzle;
import com.cyberescape.entity.enums.PuzzleType;
import com.cyberescape.util.TextNormalizer;
import java.util.List;
import org.springframework.stereotype.Component;

/** Exige l'identification de la vulnérabilité ET la correction sécurisée. */
@Component
public class SqlInjectionValidator implements PuzzleValidator {

    private static final List<String> VULNERABILITY = List.of("sql injection", "injection sql", "sqli", "injection de sql");
    private static final List<String> FIX = List.of("preparedstatement", "prepared statement", "requete preparee",
            "parametree", "parameterized", "parametrized", "parametre", "bind");

    @Override
    public PuzzleType supportedType() {
        return PuzzleType.SQL_INJECTION;
    }

    @Override
    public boolean isCorrect(Puzzle puzzle, String answer) {
        String a = TextNormalizer.normalize(answer);
        return VULNERABILITY.stream().anyMatch(a::contains) && FIX.stream().anyMatch(a::contains);
    }
}
