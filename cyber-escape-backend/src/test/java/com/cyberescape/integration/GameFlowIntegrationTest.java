package com.cyberescape.integration;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cyberescape.entity.GameSession;
import com.cyberescape.entity.enums.SessionStatus;
import com.cyberescape.repository.GameSessionRepository;
import com.cyberescape.service.SessionCleanupService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class GameFlowIntegrationTest {

    private static final String TOKEN = "X-Session-Token";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper om;
    @Autowired
    private GameSessionRepository sessionRepository;
    @Autowired
    private SessionCleanupService cleanupService;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    private JsonNode start(String nickname) throws Exception {
        String body = mvc.perform(post("/api/game/start").contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(Map.of("nickname", nickname))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return om.readTree(body);
    }

    private JsonNode puzzle(JsonNode game, int level) throws Exception {
        String body = mvc.perform(get("/api/puzzles/" + level)
                        .param("sessionId", game.get("sessionId").asText())
                        .header(TOKEN, game.get("sessionToken").asText()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return om.readTree(body);
    }

    private JsonNode submit(JsonNode game, JsonNode puzzle, String answer) throws Exception {
        String body = mvc.perform(post("/api/puzzles/" + puzzle.get("id").asText() + "/submit")
                        .header(TOKEN, game.get("sessionToken").asText())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(Map.of(
                                "sessionId", game.get("sessionId").asText(), "answer", answer))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return om.readTree(body);
    }

    @Test
    void healthEndpointIsUp() throws Exception {
        mvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.database").value("UP"));
    }

    @Test
    void invalidNicknameIsRejected() throws Exception {
        mvc.perform(post("/api/game/start").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nickname\":\"<script>\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/game/start").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void startReturnsSecretTokenAndUnlocksOnlyLevelOne() throws Exception {
        JsonNode game = start("Alice");
        org.junit.jupiter.api.Assertions.assertTrue(game.get("sessionToken").asText().length() >= 40);

        mvc.perform(get("/api/puzzles").param("sessionId", game.get("sessionId").asText())
                        .header(TOKEN, game.get("sessionToken").asText()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("UNLOCKED"))
                .andExpect(jsonPath("$[1].status").value("LOCKED"))
                .andExpect(jsonPath("$[2].status").value("LOCKED"));
    }

    @Test
    void lockedLevelIsForbidden() throws Exception {
        JsonNode game = start("Bob");
        mvc.perform(get("/api/puzzles/2").param("sessionId", game.get("sessionId").asText())
                        .header(TOKEN, game.get("sessionToken").asText()))
                .andExpect(status().isForbidden());
    }

    @Test
    void missingOrWrongTokenIsUnauthorized() throws Exception {
        JsonNode game = start("Carol");
        String id = game.get("sessionId").asText();
        mvc.perform(get("/api/game/" + id)).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/game/" + id).header(TOKEN, "forged")).andExpect(status().isUnauthorized());
    }

    @Test
    void puzzleResponseNeverContainsSolutionOrHints() throws Exception {
        JsonNode game = start("Dave");
        mvc.perform(get("/api/puzzles/1").param("sessionId", game.get("sessionId").asText())
                        .header(TOKEN, game.get("sessionToken").asText()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.solution").doesNotExist())
                .andExpect(jsonPath("$.hints").doesNotExist())
                .andExpect(content().string(not(containsString("PreparedStatement"))));
    }

    @Test
    void wrongAnswerDoesNotUnlockNextLevel() throws Exception {
        JsonNode game = start("Eve");
        JsonNode result = submit(game, puzzle(game, 1), "XSS");
        org.junit.jupiter.api.Assertions.assertFalse(result.get("correct").asBoolean());
        org.junit.jupiter.api.Assertions.assertEquals(1, result.get("attemptsUsed").asInt());

        mvc.perform(get("/api/puzzles/2").param("sessionId", game.get("sessionId").asText())
                        .header(TOKEN, game.get("sessionToken").asText()))
                .andExpect(status().isForbidden());
    }

    @Test
    void submittingWithAnotherSessionsTokenIsRejected() throws Exception {
        JsonNode victim = start("Victim");
        JsonNode attacker = start("Attacker");
        JsonNode puzzle = puzzle(victim, 1);
        mvc.perform(post("/api/puzzles/" + puzzle.get("id").asText() + "/submit")
                        .header(TOKEN, attacker.get("sessionToken").asText())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(Map.of(
                                "sessionId", victim.get("sessionId").asText(), "answer", "x"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void fullGameWithOneHintScoresServerSideAndAppearsInLeaderboard() throws Exception {
        JsonNode game = start("Frank");
        String id = game.get("sessionId").asText();
        String token = game.get("sessionToken").asText();

        mvc.perform(post("/api/game/" + id + "/hint").header(TOKEN, token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.penalty").value(20));

        JsonNode r1 = submit(game, puzzle(game, 1), "SQL injection, à corriger avec PreparedStatement");
        org.junit.jupiter.api.Assertions.assertTrue(r1.get("correct").asBoolean());
        org.junit.jupiter.api.Assertions.assertTrue(r1.get("nextLevelUnlocked").asBoolean());

        JsonNode r2 = submit(game, puzzle(game, 2), "le pirate est dans le réseau");
        org.junit.jupiter.api.Assertions.assertTrue(r2.get("correct").asBoolean());

        JsonNode r3 = submit(game, puzzle(game, 3), "m.karim");
        org.junit.jupiter.api.Assertions.assertTrue(r3.get("correct").asBoolean());
        org.junit.jupiter.api.Assertions.assertTrue(r3.get("nextLevelUnlocked").asBoolean());

        JsonNode r4 = submit(game, puzzle(game, 4), "XSS + échappement HTML");
        org.junit.jupiter.api.Assertions.assertTrue(r4.get("correct").asBoolean());

        JsonNode r5 = submit(game, puzzle(game, 5), "cyber-secret-2025");
        org.junit.jupiter.api.Assertions.assertTrue(r5.get("correct").asBoolean());

        JsonNode r6 = submit(game, puzzle(game, 6), "password");
        org.junit.jupiter.api.Assertions.assertTrue(r6.get("correct").asBoolean());

        JsonNode r7 = submit(game, puzzle(game, 7), "verify-account-login.ru");
        org.junit.jupiter.api.Assertions.assertTrue(r7.get("gameCompleted").asBoolean());
        org.junit.jupiter.api.Assertions.assertEquals(680, r7.get("score").asInt());

        mvc.perform(get("/api/game/" + id + "/result").header(TOKEN, token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.score").value(680))
                .andExpect(jsonPath("$.solvedPuzzles").value(7))
                .andExpect(jsonPath("$.totalPuzzles").value(7));

        mvc.perform(get("/api/leaderboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Frank")));

        // La partie est terminée : plus de soumission ni de seconde clôture
        mvc.perform(post("/api/game/" + id + "/finish").header(TOKEN, token)).andExpect(status().isConflict());
    }

    @Test
    void leaderboardDeduplicatesByNicknameKeepingBestRun() throws Exception {
        // Partie 1 : avec 1 indice (680 pts)
        JsonNode run1 = start("DupPlayer");
        mvc.perform(post("/api/game/" + run1.get("sessionId").asText() + "/hint")
                        .header(TOKEN, run1.get("sessionToken").asText()))
                .andExpect(status().isOk());
        solveAll(run1);

        // Partie 2 : sans indice (700 pts)
        JsonNode run2 = start("dupplayer");
        solveAll(run2);

        String lb = mvc.perform(get("/api/leaderboard"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode entries = om.readTree(lb);
        long matches = 0;
        int bestScore = -1;
        for (JsonNode entry : entries) {
            if ("dupplayer".equalsIgnoreCase(entry.get("nickname").asText())) {
                matches++;
                bestScore = entry.get("score").asInt();
            }
        }
        org.junit.jupiter.api.Assertions.assertEquals(1, matches);
        org.junit.jupiter.api.Assertions.assertEquals(700, bestScore);
    }

    @Test
    void staleInProgressSessionIsAbandonedByCleanup() throws Exception {
        JsonNode game = start("StaleUser");
        UUID sessionId = UUID.fromString(game.get("sessionId").asText());
        jdbcTemplate.update("update game_sessions set started_at = ? where id = ?",
                java.sql.Timestamp.from(Instant.now().minus(25, ChronoUnit.HOURS)), sessionId);

        int cleaned = cleanupService.abandonStaleSessions();
        org.junit.jupiter.api.Assertions.assertTrue(cleaned >= 1);

        GameSession updated = sessionRepository.findById(sessionId).orElseThrow();
        org.junit.jupiter.api.Assertions.assertEquals(SessionStatus.ABANDONED, updated.getStatus());
    }

    private void solveAll(JsonNode game) throws Exception {
        submit(game, puzzle(game, 1), "SQL injection PreparedStatement");
        submit(game, puzzle(game, 2), "le pirate est dans le réseau");
        submit(game, puzzle(game, 3), "m.karim");
        submit(game, puzzle(game, 4), "XSS escape");
        submit(game, puzzle(game, 5), "cyber-secret-2025");
        submit(game, puzzle(game, 6), "password");
        submit(game, puzzle(game, 7), "verify-account-login.ru");
    }

    @Test
    void cannotFinishTwice() throws Exception {
        JsonNode game = start("Grace");
        String id = game.get("sessionId").asText();
        String token = game.get("sessionToken").asText();
        mvc.perform(post("/api/game/" + id + "/finish").header(TOKEN, token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ABANDONED"));
        mvc.perform(post("/api/game/" + id + "/finish").header(TOKEN, token)).andExpect(status().isConflict());
    }
}
