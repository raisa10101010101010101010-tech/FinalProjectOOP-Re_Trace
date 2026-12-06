package com.retrace.backend.repository;

import com.retrace.backend.model.Score;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ScoreRepository extends JpaRepository<Score, UUID> {

    // Derived query: Spring Data mewajibkan awalan "findBy" (setara "findPointGreaterThan" di soal)
    List<Score> findByPointGreaterThan(Integer minValue);

    List<Score> findAllByOrderByCreatedAtDesc();

    List<Score> findByUserIdOrderByCreatedAtDesc(UUID userId);

    // Native query: leaderboard per game + stage, urut point DESC
    @Query(value = "SELECT * FROM scores s WHERE s.game_type = :gameType AND s.stage = :stage "
            + "ORDER BY s.point DESC LIMIT :limit", nativeQuery = true)
    List<Score> findTopScores(@Param("gameType") String gameType,
                              @Param("stage") Integer stage,
                              @Param("limit") Integer limit);
}
