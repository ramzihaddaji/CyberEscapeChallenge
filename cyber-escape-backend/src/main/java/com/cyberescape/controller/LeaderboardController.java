package com.cyberescape.controller;

import com.cyberescape.dto.LeaderboardEntry;
import com.cyberescape.service.GameService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leaderboard")
@RequiredArgsConstructor
@Validated
@Tag(name = "Leaderboard")
public class LeaderboardController {

    private final GameService gameService;

    @Operation(summary = "Classement dédoublonné par pseudonyme : score décroissant puis temps croissant")
    @GetMapping
    public List<LeaderboardEntry> leaderboard(@RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit) {
        return gameService.leaderboard(limit);
    }
}
