package com.cyberescape.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.cyberescape.entity.GameSession;
import com.cyberescape.exception.InvalidSessionTokenException;
import com.cyberescape.repository.GameSessionRepository;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SessionAuthenticatorTest {

    @Mock
    private GameSessionRepository repository;

    private final SessionTokenService tokens = new SessionTokenService();

    @Test
    void validTokenIsAccepted() {
        String token = tokens.generate();
        GameSession session = new GameSession();
        session.setTokenHash(tokens.hash(token));
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.of(session));

        assertDoesNotThrow(() -> new SessionAuthenticator(repository, tokens).authenticate(id, token));
    }

    @Test
    void wrongTokenIsRejected() {
        GameSession session = new GameSession();
        session.setTokenHash(tokens.hash(tokens.generate()));
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.of(session));

        assertThrows(InvalidSessionTokenException.class,
                () -> new SessionAuthenticator(repository, tokens).authenticate(id, "forged"));
    }

    @Test
    void unknownSessionIsRejectedWithSameError() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(InvalidSessionTokenException.class,
                () -> new SessionAuthenticator(repository, tokens).authenticate(id, "anything"));
    }
}
