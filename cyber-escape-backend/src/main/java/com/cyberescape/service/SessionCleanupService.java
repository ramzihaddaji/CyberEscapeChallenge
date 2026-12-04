package com.cyberescape.service;

import com.cyberescape.entity.enums.SessionStatus;
import com.cyberescape.repository.GameSessionRepository;
import java.time.Duration;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Clôture automatiquement les sessions IN_PROGRESS abandonnées depuis plus de 24 h. */
@Slf4j
@Service
@RequiredArgsConstructor
public class SessionCleanupService {

    static final Duration STALE_THRESHOLD = Duration.ofHours(24);

    private final GameSessionRepository sessionRepository;

    @Scheduled(fixedDelayString = "${app.game.cleanup-interval-ms:3600000}")
    @Transactional
    public int abandonStaleSessions() {
        Instant now = Instant.now();
        Instant cutoff = now.minus(STALE_THRESHOLD);
        int updated = sessionRepository.abandonStaleSessions(
                SessionStatus.IN_PROGRESS, SessionStatus.ABANDONED, cutoff, now);
        if (updated > 0) {
            log.info("{} session(s) inactive(s) depuis plus de 24 h marquée(s) ABANDONED", updated);
        }
        return updated;
    }
}
