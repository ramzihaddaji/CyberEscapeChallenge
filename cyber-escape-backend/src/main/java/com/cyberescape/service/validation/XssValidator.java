package com.cyberescape.service.validation;

import com.cyberescape.entity.Puzzle;
import com.cyberescape.entity.enums.PuzzleType;
import com.cyberescape.util.TextNormalizer;
import java.util.List;
import org.springframework.stereotype.Component;

/** Exige l'identification de la vulnérabilité XSS et de la protection associée. */
@Component
public class XssValidator implements PuzzleValidator {

    private static final List<String> VULNERABILITY = List.of("xss", "cross-site scripting", "cross site scripting");
    private static final List<String> FIX = List.of(
            "echappement", "echapper", "escape", "encodage", "encoder", "encode",
            "sanitiz", "assainiss", "textcontent", "csp");

    @Override
    public PuzzleType supportedType() {
        return PuzzleType.XSS_ANALYSIS;
    }

    @Override
    public boolean isCorrect(Puzzle puzzle, String answer) {
        String a = TextNormalizer.normalize(answer);
        return VULNERABILITY.stream().anyMatch(a::contains) && FIX.stream().anyMatch(a::contains);
    }
}
