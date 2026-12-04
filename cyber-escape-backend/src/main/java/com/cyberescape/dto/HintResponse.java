package com.cyberescape.dto;

public record HintResponse(int level, int hintNumber, String hint, int hintsRemaining, int penalty, int score) {}
