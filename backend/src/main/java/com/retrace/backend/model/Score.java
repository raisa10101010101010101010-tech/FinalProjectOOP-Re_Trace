package com.retrace.backend.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "scores")
public class Score {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false, length = 20)
    private String username;

    /** NONOGRAM / SNAKE / MINESWEEPER (sama dengan MiniGameType di game). */
    @Column(nullable = false, length = 20)
    private String gameType;

    /** Index stage, mulai dari 0 (sama dengan stageIndex di game). */
    @Column(nullable = false)
    private Integer stage;

    @Column(nullable = false)
    private Integer point;

    /** EASY / NORMAL / HARD. */
    @Column(nullable = false, length = 10)
    private String difficulty;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    public Score() { }

    public Score(UUID userId, String username, String gameType, Integer stage, Integer point, String difficulty) {
        this.userId = userId;
        this.username = username;
        this.gameType = gameType;
        this.stage = stage;
        this.point = point;
        this.difficulty = difficulty;
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getGameType() { return gameType; }
    public Integer getStage() { return stage; }
    public Integer getPoint() { return point; }
    public String getDifficulty() { return difficulty; }
    public Instant getCreatedAt() { return createdAt; }
}
