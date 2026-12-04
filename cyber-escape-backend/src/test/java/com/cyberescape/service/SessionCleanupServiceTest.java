package com.cyberescape.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cyberescape.entity.enums.SessionStatus;
import com.cyberescape.repository.GameSessionRepository;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class SessionCleanupServiceTest {

    @Test
    void abandonStaleSessionsUses24HourCutoff() {
        GameSessionRepository repo = mock(GameSessionRepository.class);
        when(repo.abandonStaleSessions(any(), any(), any(), any())).thenReturn(3);
        SessionCleanupService service = new SessionCleanupService(repo);

        int count = service.abandonStaleSessions();

        assertEquals(3, count);
        ArgumentCaptor<Instant> cutoffCaptor = ArgumentCaptor.forClass(Instant.class);
        ArgumentCaptor<Instant> nowCaptor = ArgumentCaptor.forClass(Instant.class);
        verify(repo).abandonStaleSessions(
                eq(SessionStatus.IN_PROGRESS),
                eq(SessionStatus.ABANDONED),
                cutoffCaptor.capture(),
                nowCaptor.capture());
        assertEquals(Duration.ofHours(24), Duration.between(cutoffCaptor.getValue(), nowCaptor.getValue()));
        assertTrue(cutoffCaptor.getValue().isBefore(nowCaptor.getValue()));
    }
}
