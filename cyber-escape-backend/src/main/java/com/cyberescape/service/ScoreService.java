package com.cyberescape.service;

import com.cyberescape.config.AppProperties;
import com.cyberescape.entity.PlayerProgress;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Le score est toujours recalculé côté serveur : points gagnés - pénalités d'indices. */
@Service
@RequiredArgsConstructor
public class ScoreService {

    private final AppProperties props;

    public int compute(List<PlayerProgress> progresses) {
        int points = progresses.stream().mapToInt(PlayerProgress::getPointsAwarded).sum();
        int hints = progresses.stream().mapToInt(PlayerProgress::getHintsUsed).sum();
        return Math.max(0, points - hints * props.game().hintPenalty());
    }
}
