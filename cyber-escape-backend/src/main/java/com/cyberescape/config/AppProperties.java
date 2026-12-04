package com.cyberescape.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(Game game, Cors cors, RateLimit rateLimit) {

    public record Game(int pointsPerPuzzle, int hintPenalty, int maxHintsPerPuzzle, int maxAttemptsPerPuzzle) {}

    public record Cors(List<String> allowedOrigins) {}

    public record RateLimit(boolean enabled, int windowSeconds, int maxRequests, int maxSubmissions) {}
}
