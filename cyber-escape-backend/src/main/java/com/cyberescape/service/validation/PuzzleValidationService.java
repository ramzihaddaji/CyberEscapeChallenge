package com.cyberescape.service.validation;

import com.cyberescape.entity.Puzzle;
import com.cyberescape.entity.enums.PuzzleType;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class PuzzleValidationService {

    private final Map<PuzzleType, PuzzleValidator> validators = new EnumMap<>(PuzzleType.class);

    public PuzzleValidationService(List<PuzzleValidator> validatorList) {
        validatorList.forEach(v -> validators.put(v.supportedType(), v));
    }

    public boolean validate(Puzzle puzzle, String answer) {
        if (answer == null || answer.isBlank()) {
            return false;
        }
        PuzzleValidator validator = validators.get(puzzle.getType());
        if (validator == null) {
            throw new IllegalStateException("Aucun validateur pour " + puzzle.getType());
        }
        return validator.isCorrect(puzzle, answer);
    }
}
