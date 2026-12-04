package com.cyberescape.service;

import com.cyberescape.config.AppProperties;
import com.cyberescape.dto.*;
import com.cyberescape.entity.GameSession;
import com.cyberescape.entity.Player;
import com.cyberescape.entity.PlayerProgress;
import com.cyberescape.entity.Puzzle;
import com.cyberescape.entity.enums.ProgressStatus;
import com.cyberescape.entity.enums.SessionStatus;
import com.cyberescape.exception.BusinessException;
import com.cyberescape.mapper.GameMapper;
import com.cyberescape.repository.GameSessionRepository;
import com.cyberescape.repository.PlayerProgressRepository;
import com.cyberescape.repository.PlayerRepository;
import com.cyberescape.repository.PuzzleRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GameService {

    private final PlayerRepository playerRepository;
    private final PuzzleRepository puzzleRepository;
    private final GameSessionRepository sessionRepository;
    private final PlayerProgressRepository progressRepository;
    private final SessionTokenService tokenService;
    private final SessionAuthenticator authenticator;
    private final ScoreService scoreService;
    private final GameMapper mapper;
    private final AppProperties props;

    @Transactional
    public StartGameResponse start(StartGameRequest request) {
        List<Puzzle> puzzles = puzzleRepository.findAllByOrderByLevelAsc();
        if (puzzles.isEmpty()) {
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE, "Aucune énigme disponible.");
        }

        Player player = new Player();
        player.setNickname(request.nickname().trim());
        playerRepository.save(player);

        String rawToken = tokenService.generate();
        GameSession session = new GameSession();
        session.setPlayer(player);
        session.setTokenHash(tokenService.hash(rawToken));
        session.setStatus(SessionStatus.IN_PROGRESS);
        session.setCurrentLevel(puzzles.get(0).getLevel());
        session.setStartedAt(Instant.now());
        sessionRepository.save(session);

        List<PlayerProgress> progresses = new ArrayList<>();
        IntStream.range(0, puzzles.size()).forEach(i -> {
            PlayerProgress p = new PlayerProgress();
            p.setSession(session);
            p.setPuzzle(puzzles.get(i));
            p.setStatus(i == 0 ? ProgressStatus.UNLOCKED : ProgressStatus.LOCKED);
            progresses.add(p);
        });
        progressRepository.saveAll(progresses);

        return mapper.toStartResponse(session, player, rawToken, puzzles.size());
    }

    @Transactional(readOnly = true)
    public GameStateResponse getState(UUID sessionId, String token) {
        GameSession session = authenticator.authenticate(sessionId, token);
        return mapper.toState(session, progressRepository.findAllBySessionId(sessionId));
    }

    @Transactional
    public GameResultResponse finish(UUID sessionId, String token) {
        GameSession session = authenticator.authenticateForUpdate(sessionId, token);
        requireInProgress(session);
        List<PlayerProgress> progresses = progressRepository.findAllBySessionId(sessionId);
        boolean allSolved = progresses.stream().allMatch(p -> p.getStatus() == ProgressStatus.COMPLETED);
        finalizeSession(session, progresses, allSolved ? SessionStatus.COMPLETED : SessionStatus.ABANDONED);
        return mapper.toResult(session, progresses);
    }

    @Transactional(readOnly = true)
    public GameResultResponse getResult(UUID sessionId, String token) {
        GameSession session = authenticator.authenticate(sessionId, token);
        List<PlayerProgress> progresses = progressRepository.findAllBySessionId(sessionId);
        return mapper.toResult(session, progresses);
    }

    @Transactional
    public HintResponse useHint(UUID sessionId, String token) {
        GameSession session = authenticator.authenticateForUpdate(sessionId, token);
        requireInProgress(session);
        List<PlayerProgress> progresses = progressRepository.findAllBySessionId(sessionId);

        PlayerProgress current = progresses.stream()
                .filter(p -> p.getStatus() == ProgressStatus.UNLOCKED)
                .findFirst()
                .orElseThrow(() -> new BusinessException(HttpStatus.CONFLICT, "Aucune énigme active."));

        List<String> hints = current.getPuzzle().getHintList();
        int maxHints = Math.min(props.game().maxHintsPerPuzzle(), hints.size());
        if (current.getHintsUsed() >= maxHints) {
            throw new BusinessException(HttpStatus.CONFLICT, "Plus aucun indice disponible pour ce niveau.");
        }

        current.setHintsUsed(current.getHintsUsed() + 1);
        session.setHintsUsed(session.getHintsUsed() + 1);
        session.setScore(scoreService.compute(progresses));

        int number = current.getHintsUsed();
        return new HintResponse(current.getPuzzle().getLevel(), number, hints.get(number - 1),
                maxHints - number, props.game().hintPenalty(), session.getScore());
    }

    @Transactional(readOnly = true)
    public List<LeaderboardEntry> leaderboard(int limit) {
        int fetchLimit = Math.min(Math.max(limit * 10, 500), 2000);
        List<GameSession> candidates = sessionRepository.findLeaderboard(
                SessionStatus.COMPLETED, PageRequest.of(0, fetchLimit));
        Set<String> seenNicknames = new HashSet<>();
        List<LeaderboardEntry> entries = new ArrayList<>(limit);
        for (GameSession s : candidates) {
            String key = s.getPlayer().getNickname().trim().toLowerCase(Locale.ROOT);
            if (!seenNicknames.add(key)) {
                continue;
            }
            entries.add(new LeaderboardEntry(
                    entries.size() + 1,
                    s.getPlayer().getNickname(),
                    s.getScore(),
                    s.getDurationSeconds(),
                    s.getFinishedAt()));
            if (entries.size() >= limit) {
                break;
            }
        }
        return entries;
    }

    /** Clôture la partie : statut, durée et score définitifs (calculés côté serveur). */
    public void finalizeSession(GameSession session, List<PlayerProgress> progresses, SessionStatus status) {
        Instant now = Instant.now();
        session.setStatus(status);
        session.setFinishedAt(now);
        session.setDurationSeconds(Duration.between(session.getStartedAt(), now).getSeconds());
        session.setScore(scoreService.compute(progresses));
    }

    private void requireInProgress(GameSession session) {
        if (session.getStatus() != SessionStatus.IN_PROGRESS) {
            throw new BusinessException(HttpStatus.CONFLICT, "Cette partie est déjà terminée.");
        }
    }
}
