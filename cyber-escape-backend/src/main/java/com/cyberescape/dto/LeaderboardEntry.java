package com.cyberescape.dto;

import java.time.Instant;

public record LeaderboardEntry(int rank, String nickname, int score, long durationSeconds, Instant finishedAt) {}
