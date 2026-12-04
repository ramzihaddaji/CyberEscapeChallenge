package com.cyberescape.dto;

import com.cyberescape.entity.enums.SessionStatus;
import java.time.Instant;
import java.util.UUID;

public record GameResultResponse(UUID sessionId, String nickname, SessionStatus status, int score,
                                 int solvedPuzzles, int totalPuzzles, int hintsUsed, Long durationSeconds,
                                 Instant startedAt, Instant finishedAt) {}
