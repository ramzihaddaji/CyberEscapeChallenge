package com.cyberescape.service;

import com.cyberescape.entity.GameSession;
import com.cyberescape.exception.InvalidSessionTokenException;
import com.cyberescape.repository.GameSessionRepository;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Vérifie que l'appelant possède bien le jeton secret de la session. */
@Component
@RequiredArgsConstructor
public class SessionAuthenticator {

    private final GameSessionRepository sessions;
    private final SessionTokenService tokens;

    public GameSession authenticate(UUID sessionId, String token) {
        return check(sessions.findById(sessionId), token);
    }

    public GameSession authenticateForUpdate(UUID sessionId, String token) {
        return check(sessions.findByIdForUpdate(sessionId), token);
    }

    private GameSession check(Optional<GameSession> session, String token) {
        GameSession s = session.orElseThrow(InvalidSessionTokenException::new);
        if (!tokens.matches(token, s.getTokenHash())) {
            throw new InvalidSessionTokenException();
        }
        return s;
    }
}
