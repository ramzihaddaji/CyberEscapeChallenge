package com.cyberescape.dto;

import com.cyberescape.entity.enums.PuzzleType;
import java.util.UUID;

/** Volontairement sans solution ni indices. */
public record PuzzleResponse(UUID id, int level, PuzzleType type, String title, String description, String content,
                             int attempts, int maxAttempts, int hintsUsed, int maxHints) {}
