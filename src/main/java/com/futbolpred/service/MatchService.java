package com.futbolpred.service;

import com.futbolpred.dto.*;
import com.futbolpred.exception.MatchNotFoundException;
import com.futbolpred.model.Match;
import com.futbolpred.model.Prediction;
import com.futbolpred.model.Tournament;
import com.futbolpred.model.Team;
import com.futbolpred.repository.MatchRepository;
import com.futbolpred.repository.PredictionRepository;
import com.futbolpred.repository.TeamRepository;
import com.futbolpred.repository.TournamentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MatchService {

    private final MatchRepository matchRepository;
    private final TournamentRepository tournamentRepository;
    private final TeamRepository teamRepository;
    private final PredictionRepository predictionRepository;

    @Transactional(readOnly = true)
    public List<MatchResponse> getMatches(UUID tournamentId, Integer round, String status) {
        List<Match> matches;

        if (tournamentId != null && round != null) {
            matches = matchRepository.findByTournamentIdAndRoundNumber(tournamentId, round);
        } else if (tournamentId != null) {
            matches = matchRepository.findByTournamentIdOrderByRoundNumberAscMatchDateAsc(tournamentId);
        } else if (status != null) {
            matches = matchRepository.findByStatus(Match.MatchStatus.valueOf(status));
        } else {
            matches = matchRepository.findAll();
        }

        return matches.stream().map(this::toMatchResponse).toList();
    }

    @Transactional(readOnly = true)
    public MatchResponse getMatch(UUID id) {
        Match match = matchRepository.findById(id)
                .orElseThrow(() -> new MatchNotFoundException("Match not found: " + id));
        return toMatchResponse(match);
    }

    @Transactional
    public MatchResponse createMatch(MatchRequest request) {
        Tournament tournament = tournamentRepository.findById(request.getTournamentId())
                .orElseThrow(() -> new RuntimeException("Tournament not found: " + request.getTournamentId()));

        Team homeTeam = teamRepository.findById(request.getHomeTeamId())
                .orElseThrow(() -> new RuntimeException("Home team not found: " + request.getHomeTeamId()));

        Team awayTeam = teamRepository.findById(request.getAwayTeamId())
                .orElseThrow(() -> new RuntimeException("Away team not found: " + request.getAwayTeamId()));

        if (homeTeam.getId().equals(awayTeam.getId())) {
            throw new RuntimeException("Home and away teams cannot be the same");
        }

        Match match = Match.builder()
                .tournament(tournament)
                .homeTeam(homeTeam)
                .awayTeam(awayTeam)
                .matchDate(request.getMatchDate())
                .roundNumber(request.getRoundNumber())
                .status(Match.MatchStatus.SCHEDULED)
                .build();

        match = matchRepository.save(match);
        return toMatchResponse(match);
    }

    @Transactional
    public MatchResponse updateMatch(UUID id, MatchRequest request) {
        Match match = matchRepository.findById(id)
                .orElseThrow(() -> new MatchNotFoundException("Match not found: " + id));

        if (request.getTournamentId() != null) {
            Tournament tournament = tournamentRepository.findById(request.getTournamentId())
                    .orElseThrow(() -> new RuntimeException("Tournament not found: " + request.getTournamentId()));
            match.setTournament(tournament);
        }
        if (request.getHomeTeamId() != null) {
            Team homeTeam = teamRepository.findById(request.getHomeTeamId())
                    .orElseThrow(() -> new RuntimeException("Home team not found: " + request.getHomeTeamId()));
            match.setHomeTeam(homeTeam);
        }
        if (request.getAwayTeamId() != null) {
            Team awayTeam = teamRepository.findById(request.getAwayTeamId())
                    .orElseThrow(() -> new RuntimeException("Away team not found: " + request.getAwayTeamId()));
            match.setAwayTeam(awayTeam);
        }
        if (request.getMatchDate() != null) {
            match.setMatchDate(request.getMatchDate());
        }
        if (request.getRoundNumber() != null) {
            match.setRoundNumber(request.getRoundNumber());
        }

        match = matchRepository.save(match);
        return toMatchResponse(match);
    }

    @Transactional
    public MatchResponse setMatchResult(UUID id, MatchResultRequest request) {
        Match match = matchRepository.findById(id)
                .orElseThrow(() -> new MatchNotFoundException("Match not found: " + id));

        match.setHomeScore(request.getHomeScore());
        match.setAwayScore(request.getAwayScore());
        match.setStatus(Match.MatchStatus.PLAYED);
        match = matchRepository.save(match);

        calculatePredictionPoints(match);

        return toMatchResponse(match);
    }

    private void calculatePredictionPoints(Match match) {
        int actualHome = match.getHomeScore();
        int actualAway = match.getAwayScore();

        List<Prediction> predictions = predictionRepository.findByMatchId(match.getId());

        for (Prediction prediction : predictions) {
            int predHome = prediction.getPredictedHomeScore();
            int predAway = prediction.getPredictedAwayScore();

            int points = 0;

            // Check for exact score: 3 points
            if (predHome == actualHome && predAway == actualAway) {
                points = 3;
            } else {
                // Check for correct result (winner or draw): 1 point
                String actualResult = determineResult(actualHome, actualAway);
                String predictedResult = determineResult(predHome, predAway);
                if (actualResult.equals(predictedResult)) {
                    points = 1;
                }
            }

            prediction.setPointsEarned(points);
            predictionRepository.save(prediction);
        }
    }

    private String determineResult(int homeScore, int awayScore) {
        if (homeScore > awayScore) {
            return "HOME_WIN";
        } else if (homeScore < awayScore) {
            return "AWAY_WIN";
        } else {
            return "DRAW";
        }
    }

    private MatchResponse toMatchResponse(Match match) {
        return MatchResponse.builder()
                .id(match.getId())
                .tournamentName(match.getTournament().getName())
                .homeTeamName(match.getHomeTeam().getName())
                .homeTeamShortName(match.getHomeTeam().getShortName())
                .awayTeamName(match.getAwayTeam().getName())
                .awayTeamShortName(match.getAwayTeam().getShortName())
                .matchDate(match.getMatchDate())
                .homeScore(match.getHomeScore())
                .awayScore(match.getAwayScore())
                .status(match.getStatus().name())
                .roundNumber(match.getRoundNumber())
                .build();
    }
}