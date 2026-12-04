package com.cyberescape.dto;

import com.cyberescape.entity.enums.SessionStatus;
import java.time.Instant;
import java.util.UUID;

/** sessionToken n'est renvoyé qu'une seule fois : le client doit le conserver. */
public record StartGameResponse(UUID sessionId, String sessionToken, String nickname, SessionStatus status,
                                int currentLevel, int totalLevels, Instant startedAt) {}
