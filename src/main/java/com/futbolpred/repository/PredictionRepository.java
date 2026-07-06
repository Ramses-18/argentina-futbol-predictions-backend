package com.futbolpred.repository;

import com.futbolpred.model.Prediction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PredictionRepository extends JpaRepository<Prediction, UUID> {

    Optional<Prediction> findByUserIdAndMatchId(UUID userId, UUID matchId);

    List<Prediction> findByUserId(UUID userId);

    List<Prediction> findByMatchId(UUID matchId);

    boolean existsByUserIdAndMatchId(UUID userId, UUID matchId);
}