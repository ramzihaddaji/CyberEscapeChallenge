package com.cyberescape.dto;

import com.cyberescape.entity.enums.SessionStatus;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record GameStateResponse(UUID sessionId, String nickname, SessionStatus status, int currentLevel,
                                int score, int hintsUsed, Instant startedAt, Instant finishedAt,
                                List<ProgressDto> progress) {}
