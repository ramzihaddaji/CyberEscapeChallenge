package com.cyberescape.service;

import com.cyberescape.config.AppProperties;
import com.cyberescape.dto.ProgressDto;
import com.cyberescape.dto.PuzzleResponse;
import com.cyberescape.dto.SubmitAnswerRequest;
import com.cyberescape.dto.SubmitAnswerResponse;
import com.cyberescape.entity.GameSession;
import com.cyberescape.entity.PlayerProgress;
import com.cyberescape.entity.PuzzleAttempt;
import com.cyberescape.entity.enums.ProgressStatus;
import com.cyberescape.entity.enums.SessionStatus;
import com.cyberescape.exception.BusinessException;
import com.cyberescape.exception.LevelLockedException;
import com.cyberescape.exception.ResourceNotFoundException;
import com.cyberescape.exception.TooManyAttemptsException;
import com.cyberescape.mapper.GameMapper;
import com.cyberescape.repository.PlayerProgressRepository;
import com.cyberescape.repository.PuzzleAttemptRepository;
import com.cyberescape.service.validation.PuzzleValidationService;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PuzzleService {

    private final PlayerProgressRepository progressRepository;
    private final PuzzleAttemptRepository attemptRepository;
    private final SessionAuthenticator authenticator;
    private final PuzzleValidationService validationService;
    private final ScoreService scoreService;
    private final GameService gameService;
    private final GameMapper mapper;
    private final AppProperties props;

    /** Liste des niveaux avec leur statut (sans contenu ni solution). */
    @Transactional(readOnly = true)
    public List<ProgressDto> listPuzzles(UUID sessionId, String token) {
        authenticator.authenticate(sessionId, token);
        return progressRepository.findAllBySessionId(sessionId).stream().map(mapper::toProgressDto).toList();
    }

    @Transactional(readOnly = true)
    public PuzzleResponse getByLevel(int level, UUID sessionId, String token) {
        authenticator.authenticate(sessionId, token);
        PlayerProgress progress = progressRepository.findBySessionIdAndLevel(sessionId, level)
                .orElseThrow(() -> new ResourceNotFoundException("Énigme introuvable."));
        if (progress.getStatus() == ProgressStatus.LOCKED) {
            throw new LevelLockedException(level);
        }
        return mapper.toPuzzleResponse(progress);
    }

    @Transactional
    public SubmitAnswerResponse submit(UUID puzzleId, SubmitAnswerRequest request, String token) {
        GameSession session = authenticator.authenticateForUpdate(request.sessionId(), token);
        if (session.getStatus() != SessionStatus.IN_PROGRESS) {
            throw new BusinessException(HttpStatus.CONFLICT, "Cette partie est déjà terminée.");
        }

        List<PlayerProgress> all = progressRepository.findAllBySessionId(session.getId());
        PlayerProgress progress = all.stream()
                .filter(p -> p.getPuzzle().getId().equals(puzzleId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Énigme introuvable pour cette partie."));

        if (progress.getStatus() == ProgressStatus.LOCKED) {
            throw new LevelLockedException(progress.getPuzzle().getLevel());
        }
        if (progress.getStatus() == ProgressStatus.COMPLETED) {
            throw new BusinessException(HttpStatus.CONFLICT, "Cette énigme est déjà résolue.");
        }
        int maxAttempts = props.game().maxAttemptsPerPuzzle();
        if (progress.getAttempts() >= maxAttempts) {
            throw new TooManyAttemptsException();
        }

        boolean correct = validationService.validate(progress.getPuzzle(), request.answer());
        progress.setAttempts(progress.getAttempts() + 1);
        recordAttempt(progress, request.answer(), correct);

        if (!correct) {
            int remaining = maxAttempts - progress.getAttempts();
            String msg = remaining > 0
                    ? "Réponse incorrecte. Il vous reste " + remaining + " tentative(s)."
                    : "Réponse incorrecte. Vous avez épuisé vos tentatives pour cette énigme.";
            return new SubmitAnswerResponse(false, msg, progress.getAttempts(), remaining, 0,
                    session.getScore(), false, false);
        }

        int points = props.game().pointsPerPuzzle();
        progress.setStatus(ProgressStatus.COMPLETED);
        progress.setPointsAwarded(points);
        progress.setCompletedAt(Instant.now());

        Optional<PlayerProgress> next = all.stream()
                .filter(p -> p.getStatus() == ProgressStatus.LOCKED)
                .findFirst();
        next.ifPresent(n -> {
            n.setStatus(ProgressStatus.UNLOCKED);
            session.setCurrentLevel(n.getPuzzle().getLevel());
        });

        session.setScore(scoreService.compute(all));
        boolean gameCompleted = all.stream().allMatch(p -> p.getStatus() == ProgressStatus.COMPLETED);
        if (gameCompleted) {
            gameService.finalizeSession(session, all, SessionStatus.COMPLETED);
        }

        String msg = gameCompleted
                ? "Mission accomplie ! Toutes les énigmes sont résolues."
                : "Bravo ! Niveau suivant débloqué.";
        return new SubmitAnswerResponse(true, msg, progress.getAttempts(), maxAttempts - progress.getAttempts(),
                points, session.getScore(), next.isPresent(), gameCompleted);
    }

    private void recordAttempt(PlayerProgress progress, String answer, boolean correct) {
        PuzzleAttempt attempt = new PuzzleAttempt();
        attempt.setProgress(progress);
        String clean = answer.replaceAll("\\p{Cntrl}", " ");
        attempt.setAnswer(clean.length() > 200 ? clean.substring(0, 200) : clean);
        attempt.setCorrect(correct);
        attemptRepository.save(attempt);
    }
}
