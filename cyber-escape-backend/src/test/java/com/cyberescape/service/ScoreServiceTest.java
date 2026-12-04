package com.cyberescape.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.cyberescape.config.AppProperties;
import com.cyberescape.entity.PlayerProgress;
import java.util.List;
import org.junit.jupiter.api.Test;

class ScoreServiceTest {

    private final ScoreService scoreService = new ScoreService(new AppProperties(
            new AppProperties.Game(100, 20, 2, 10),
            new AppProperties.Cors(List.of("http://localhost:4200")),
            new AppProperties.RateLimit(false, 60, 100, 30)));

    private PlayerProgress progress(int points, int hints) {
        PlayerProgress p = new PlayerProgress();
        p.setPointsAwarded(points);
        p.setHintsUsed(hints);
        return p;
    }

    @Test
    void scoreIsPointsMinusHintPenalties() {
        assertEquals(240, scoreService.compute(List.of(progress(100, 1), progress(100, 1), progress(100, 1))));
    }

    @Test
    void scoreNeverGoesNegative() {
        assertEquals(0, scoreService.compute(List.of(progress(0, 2), progress(0, 2))));
    }

    @Test
    void fullScoreWithoutHints() {
        assertEquals(300, scoreService.compute(List.of(progress(100, 0), progress(100, 0), progress(100, 0))));
    }
}
