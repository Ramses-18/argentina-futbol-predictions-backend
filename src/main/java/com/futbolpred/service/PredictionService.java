package com.futbolpred.service;

import com.futbolpred.dto.PredictionRequest;
import com.futbolpred.dto.PredictionResponse;
import com.futbolpred.exception.MatchNotFoundException;
import com.futbolpred.exception.PredictionNotAllowedException;
import com.futbolpred.model.Match;
import com.futbolpred.model.Prediction;
import com.futbolpred.model.User;
import com.futbolpred.repository.MatchRepository;
import com.futbolpred.repository.PredictionRepository;
import com.futbolpred.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PredictionService {

    private final PredictionRepository predictionRepository;
    private final MatchRepository matchRepository;
    private final UserRepository userRepository;

    @Transactional
    public PredictionResponse submitPrediction(String username, PredictionRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        Match match = matchRepository.findById(request.getMatchId())
                .orElseThrow(() -> new MatchNotFoundException("Match not found: " + request.getMatchId()));

        if (match.getStatus() != Match.MatchStatus.SCHEDULED) {
            throw new PredictionNotAllowedException("Cannot predict a match that has already been played or cancelled");
        }

        if (match.getMatchDate().isBefore(LocalDateTime.now())) {
            throw new PredictionNotAllowedException("Cannot predict a match that has already started");
        }

        if (predictionRepository.existsByUserIdAndMatchId(user.getId(), match.getId())) {
            throw new PredictionNotAllowedException("You have already predicted this match");
        }

        Prediction prediction = Prediction.builder()
                .user(user)
                .match(match)
                .predictedHomeScore(request.getPredictedHomeScore())
                .predictedAwayScore(request.getPredictedAwayScore())
                .pointsEarned(0)
                .build();

        prediction = predictionRepository.save(prediction);

        return toPredictionResponse(prediction);
    }

    @Transactional(readOnly = true)
    public List<PredictionResponse> getMyPredictions(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        List<Prediction> predictions = predictionRepository.findByUserId(user.getId());
        return predictions.stream().map(this::toPredictionResponse).toList();
    }

    private PredictionResponse toPredictionResponse(Prediction prediction) {
        Match match = prediction.getMatch();
        return PredictionResponse.builder()
                .id(prediction.getId())
                .matchId(match.getId())
                .homeTeamName(match.getHomeTeam().getName())
                .awayTeamName(match.getAwayTeam().getName())
                .matchDate(match.getMatchDate().toString())
                .predictedHomeScore(prediction.getPredictedHomeScore())
                .predictedAwayScore(prediction.getPredictedAwayScore())
                .pointsEarned(prediction.getPointsEarned())
                .actualHomeScore(match.getHomeScore())
                .actualAwayScore(match.getAwayScore())
                .matchStatus(match.getStatus().name())
                .build();
    }
}