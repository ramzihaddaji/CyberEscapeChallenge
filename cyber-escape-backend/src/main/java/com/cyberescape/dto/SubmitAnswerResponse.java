package com.cyberescape.dto;

public record SubmitAnswerResponse(boolean correct, String message, int attemptsUsed, int attemptsRemaining,
                                   int pointsAwarded, int score, boolean nextLevelUnlocked, boolean gameCompleted) {}
