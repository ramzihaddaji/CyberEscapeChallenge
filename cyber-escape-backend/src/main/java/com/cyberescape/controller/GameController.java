package com.cyberescape.controller;

import com.cyberescape.dto.*;
import com.cyberescape.service.GameService;
import com.cyberescape.util.ApiHeaders;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/game")
@RequiredArgsConstructor
@Tag(name = "Game", description = "Sessions de jeu, indices et résultats")
public class GameController {

    private final GameService gameService;

    @Operation(summary = "Démarrer une partie (renvoie sessionId + sessionToken, affiché une seule fois)")
    @PostMapping("/start")
    public ResponseEntity<StartGameResponse> start(@Valid @RequestBody StartGameRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(gameService.start(request));
    }

    @Operation(summary = "Progression de la session")
    @GetMapping("/{sessionId}")
    public GameStateResponse get(@PathVariable UUID sessionId,
                                 @RequestHeader(ApiHeaders.SESSION_TOKEN) String token) {
        return gameService.getState(sessionId, token);
    }

    @Operation(summary = "Terminer la partie")
    @PostMapping("/{sessionId}/finish")
    public GameResultResponse finish(@PathVariable UUID sessionId,
                                     @RequestHeader(ApiHeaders.SESSION_TOKEN) String token) {
        return gameService.finish(sessionId, token);
    }

    @Operation(summary = "Utiliser un indice sur le niveau en cours (-20 points)")
    @PostMapping("/{sessionId}/hint")
    public HintResponse hint(@PathVariable UUID sessionId,
                             @RequestHeader(ApiHeaders.SESSION_TOKEN) String token) {
        return gameService.useHint(sessionId, token);
    }

    @Operation(summary = "Résultat de la partie")
    @GetMapping("/{sessionId}/result")
    public GameResultResponse result(@PathVariable UUID sessionId,
                                     @RequestHeader(ApiHeaders.SESSION_TOKEN) String token) {
        return gameService.getResult(sessionId, token);
    }
}
