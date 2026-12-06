package com.retrace.backend.controller;

import com.retrace.backend.dto.ScoreRequest;
import com.retrace.backend.model.Score;
import com.retrace.backend.model.User;
import com.retrace.backend.service.AuthService;
import com.retrace.backend.service.ScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/scores")
@CrossOrigin(origins = "*")
public class ScoreController {

    @Autowired
    private ScoreService scoreService;

    @Autowired
    private AuthService authService;

    // GET /api/scores/{scoreId}
    @GetMapping("/{scoreId}")
    public ResponseEntity<?> getScoreById(@PathVariable UUID scoreId) {
        Optional<Score> score = scoreService.getScoreByID(scoreId);
        if (score.isPresent()) {
            return ResponseEntity.ok(score.get());
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Score dengan id " + scoreId + " tidak ditemukan"));
    }

    // POST /api/scores   (wajib login)
    @PostMapping
    public ResponseEntity<?> createScore(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestBody ScoreRequest request) {
        User user = authService.authenticate(authorization); // 401 bila belum login
        try {
            Score created = scoreService.createScore(user, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", messageOf(e)));
        }
    }

    // GET /api/scores/top?gameType=SNAKE&stage=0&limit=10   (leaderboard)
    @GetMapping("/top")
    public ResponseEntity<?> getTopScores(@RequestParam String gameType,
                                          @RequestParam Integer stage,
                                          @RequestParam(required = false) Integer limit) {
        try {
            List<Score> top = scoreService.getTopScores(gameType, stage, limit);
            return ResponseEntity.ok(top);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", messageOf(e)));
        }
    }

    // GET /api/scores/me   (riwayat score milik user yang login)
    @GetMapping("/me")
    public ResponseEntity<?> getMyScores(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        User user = authService.authenticate(authorization);
        return ResponseEntity.ok(scoreService.getScoresByUser(user));
    }

    private String messageOf(RuntimeException e) {
        return e.getMessage() == null ? "Request tidak valid" : e.getMessage();
    }
}
