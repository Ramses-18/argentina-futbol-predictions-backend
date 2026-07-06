package com.futbolpred.service;

import com.futbolpred.dto.LeaderboardEntry;
import com.futbolpred.model.Prediction;
import com.futbolpred.repository.PredictionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LeaderboardService {

    private final PredictionRepository predictionRepository;

    @Transactional(readOnly = true)
    public List<LeaderboardEntry> getLeaderboard() {
        List<Prediction> allPredictions = predictionRepository.findAll();

        Map<UUID, LeaderboardData> userStats = new HashMap<>();

        for (Prediction prediction : allPredictions) {
            UUID userId = prediction.getUser().getId();
            String username = prediction.getUser().getUsername();

            userStats.computeIfAbsent(userId, k -> new LeaderboardData(username));

            LeaderboardData data = userStats.get(userId);
            data.totalPredictions++;
            data.totalPoints += prediction.getPointsEarned();

            if (prediction.getPointsEarned() == 3) {
                data.exactResults++;
            } else if (prediction.getPointsEarned() == 1) {
                data.correctResults++;
            }
        }

        return userStats.values().stream()
                .map(data -> LeaderboardEntry.builder()
                        .username(data.username)
                        .totalPoints(data.totalPoints)
                        .correctResults((long) data.correctResults)
                        .exactResults((long) data.exactResults)
                        .totalPredictions((long) data.totalPredictions)
                        .build())
                .sorted(Comparator.comparingInt(LeaderboardEntry::getTotalPoints).reversed()
                        .thenComparing(LeaderboardEntry::getExactResults, Comparator.reverseOrder())
                        .thenComparing(LeaderboardEntry::getCorrectResults, Comparator.reverseOrder())
                        .thenComparing(LeaderboardEntry::getUsername))
                .collect(Collectors.toList());
    }

    private static class LeaderboardData {
        String username;
        int totalPoints = 0;
        int correctResults = 0;
        int exactResults = 0;
        int totalPredictions = 0;

        LeaderboardData(String username) {
            this.username = username;
        }
    }
}