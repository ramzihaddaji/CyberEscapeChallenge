package com.cyberescape.controller;

import com.cyberescape.dto.ProgressDto;
import com.cyberescape.dto.PuzzleResponse;
import com.cyberescape.dto.SubmitAnswerRequest;
import com.cyberescape.dto.SubmitAnswerResponse;
import com.cyberescape.service.PuzzleService;
import com.cyberescape.util.ApiHeaders;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/puzzles")
@RequiredArgsConstructor
@Validated
@Tag(name = "Puzzles", description = "Énigmes et soumission des réponses")
public class PuzzleController {

    private final PuzzleService puzzleService;

    @Operation(summary = "Liste des niveaux et de leur statut (verrouillé / débloqué / réussi)")
    @GetMapping
    public List<ProgressDto> list(@RequestParam UUID sessionId,
                                  @RequestHeader(ApiHeaders.SESSION_TOKEN) String token) {
        return puzzleService.listPuzzles(sessionId, token);
    }

    @Operation(summary = "Énoncé d'un niveau (403 si verrouillé)")
    @GetMapping("/{level}")
    public PuzzleResponse get(@PathVariable @Min(1) @Max(100) int level,
                              @RequestParam UUID sessionId,
                              @RequestHeader(ApiHeaders.SESSION_TOKEN) String token) {
        return puzzleService.getByLevel(level, sessionId, token);
    }

    @Operation(summary = "Soumettre une réponse")
    @PostMapping("/{puzzleId}/submit")
    public SubmitAnswerResponse submit(@PathVariable UUID puzzleId,
                                       @Valid @RequestBody SubmitAnswerRequest request,
                                       @RequestHeader(ApiHeaders.SESSION_TOKEN) String token) {
        return puzzleService.submit(puzzleId, request, token);
    }
}
