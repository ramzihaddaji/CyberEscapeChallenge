package com.cyberescape.mapper;

import com.cyberescape.config.AppProperties;
import com.cyberescape.dto.*;
import com.cyberescape.entity.GameSession;
import com.cyberescape.entity.Player;
import com.cyberescape.entity.PlayerProgress;
import com.cyberescape.entity.Puzzle;
import com.cyberescape.entity.enums.ProgressStatus;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GameMapper {

    private final AppProperties props;

    public StartGameResponse toStartResponse(GameSession s, Player player, String rawToken, int totalLevels) {
        return new StartGameResponse(s.getId(), rawToken, player.getNickname(), s.getStatus(),
                s.getCurrentLevel(), totalLevels, s.getStartedAt());
    }

    public ProgressDto toProgressDto(PlayerProgress p) {
        Puzzle z = p.getPuzzle();
        return new ProgressDto(z.getLevel(), z.getTitle(), z.getType(), p.getStatus(),
                p.getAttempts(), p.getHintsUsed(), p.getPointsAwarded());
    }

    public GameStateResponse toState(GameSession s, List<PlayerProgress> progresses) {
        return new GameStateResponse(s.getId(), s.getPlayer().getNickname(), s.getStatus(), s.getCurrentLevel(),
                s.getScore(), s.getHintsUsed(), s.getStartedAt(), s.getFinishedAt(),
                progresses.stream().map(this::toProgressDto).toList());
    }

    public GameResultResponse toResult(GameSession s, List<PlayerProgress> progresses) {
        long solved = progresses.stream().filter(p -> p.getStatus() == ProgressStatus.COMPLETED).count();
        return new GameResultResponse(s.getId(), s.getPlayer().getNickname(), s.getStatus(), s.getScore(),
                (int) solved, progresses.size(), s.getHintsUsed(), s.getDurationSeconds(),
                s.getStartedAt(), s.getFinishedAt());
    }

    public PuzzleResponse toPuzzleResponse(PlayerProgress p) {
        Puzzle z = p.getPuzzle();
        int maxHints = Math.min(props.game().maxHintsPerPuzzle(), z.getHintList().size());
        return new PuzzleResponse(z.getId(), z.getLevel(), z.getType(), z.getTitle(), z.getDescription(),
                z.getContent(), p.getAttempts(), props.game().maxAttemptsPerPuzzle(), p.getHintsUsed(), maxHints);
    }
}
