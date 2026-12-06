package com.retrace.backend.service;

import com.retrace.backend.dto.ScoreRequest;
import com.retrace.backend.model.Score;
import com.retrace.backend.model.User;
import com.retrace.backend.repository.ScoreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
public class ScoreService {
    private static final Set<String> GAME_TYPES = Set.of("NONOGRAM", "SNAKE", "MINESWEEPER");
    private static final Set<String> DIFFICULTIES = Set.of("EASY", "NORMAL", "HARD");
    private static final int MAX_STAGE = 50;
    private static final int MAX_POINT = 1_000_000;

    @Autowired
    private ScoreRepository scoreRepository;

    /** Membuat score baru untuk user yang sedang login. */
    public Score createScore(User user, ScoreRequest request) {
        if (request == null) throw new IllegalArgumentException("Body kosong");

        String gameType = normalizeGameType(request.gameType());
        if (request.stage() == null || request.stage() < 0 || request.stage() > MAX_STAGE) {
            throw new IllegalArgumentException("stage harus 0-" + MAX_STAGE);
        }
        if (request.point() == null || request.point() < 0 || request.point() > MAX_POINT) {
            throw new IllegalArgumentException("point harus 0-" + MAX_POINT);
        }
        String difficulty = request.difficulty() == null ? "NORMAL" : request.difficulty().trim().toUpperCase();
        if (!DIFFICULTIES.contains(difficulty)) {
            throw new IllegalArgumentException("difficulty harus salah satu dari " + DIFFICULTIES);
        }

        Score score = new Score(user.getId(), user.getUsername(), gameType,
                request.stage(), request.point(), difficulty);
        return scoreRepository.save(score);
    }

    public Optional<Score> getScoreByID(UUID scoreId) {
        return scoreRepository.findById(scoreId);
    }

    public List<Score> getTopScores(String gameType, Integer stage, Integer limit) {
        String type = normalizeGameType(gameType);
        if (stage == null || stage < 0) throw new IllegalArgumentException("stage wajib diisi (>= 0)");
        int size = limit == null ? 10 : Math.max(1, Math.min(limit, 100));
        return scoreRepository.findTopScores(type, stage, size);
    }

    public List<Score> getScoresByUser(User user) {
        return scoreRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
    }

    private String normalizeGameType(String gameType) {
        String type = gameType == null ? "" : gameType.trim().toUpperCase();
        if (!GAME_TYPES.contains(type)) {
            throw new IllegalArgumentException("gameType harus salah satu dari " + GAME_TYPES);
        }
        return type;
    }
}
