package com.cyberescape.dto;

import com.cyberescape.entity.enums.ProgressStatus;
import com.cyberescape.entity.enums.PuzzleType;

public record ProgressDto(int level, String title, PuzzleType type, ProgressStatus status,
                          int attempts, int hintsUsed, int pointsAwarded) {}
