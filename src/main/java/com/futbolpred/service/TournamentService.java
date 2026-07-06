package com.futbolpred.service;

import com.futbolpred.dto.TournamentResponse;
import com.futbolpred.dto.TournamentStandingsEntry;
import com.futbolpred.model.Match;
import com.futbolpred.model.Tournament;
import com.futbolpred.repository.MatchRepository;
import com.futbolpred.repository.TournamentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class TournamentService {

    private final TournamentRepository tournamentRepository;
    private final MatchRepository matchRepository;

    @Transactional(readOnly = true)
    public List<TournamentResponse> getTournaments() {
        return tournamentRepository.findAll().stream()
                .map(this::toTournamentResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TournamentStandingsEntry> getTournamentStandings(UUID tournamentId) {
        Tournament tournament = tournamentRepository.findById(tournamentId)
                .orElseThrow(() -> new RuntimeException("Tournament not found: " + tournamentId));

        List<Match> playedMatches = matchRepository.findByTournamentId(tournamentId).stream()
                .filter(m -> m.getStatus() == Match.MatchStatus.PLAYED)
                .toList();

        Map<UUID, TeamStats> teamStatsMap = new LinkedHashMap<>();

        // Initialize stats for all teams that appear in played matches
        for (Match match : playedMatches) {
            teamStatsMap.computeIfAbsent(match.getHomeTeam().getId(),
                    k -> new TeamStats(match.getHomeTeam().getName()));
            teamStatsMap.computeIfAbsent(match.getAwayTeam().getId(),
                    k -> new TeamStats(match.getAwayTeam().getName()));
        }

        // Calculate stats
        for (Match match : playedMatches) {
            TeamStats home = teamStatsMap.get(match.getHomeTeam().getId());
            TeamStats away = teamStatsMap.get(match.getAwayTeam().getId());

            int homeGoals = match.getHomeScore();
            int awayGoals = match.getAwayScore();

            home.played++;
            away.played++;
            home.goalsFor += homeGoals;
            home.goalsAgainst += awayGoals;
            away.goalsFor += awayGoals;
            away.goalsAgainst += homeGoals;

            if (homeGoals > awayGoals) {
                home.won++;
                home.points += 3;
                away.lost++;
            } else if (homeGoals < awayGoals) {
                away.won++;
                away.points += 3;
                home.lost++;
            } else {
                home.drawn++;
                home.points += 1;
                away.drawn++;
                away.points += 1;
            }
        }

        return teamStatsMap.values().stream()
                .map(ts -> TournamentStandingsEntry.builder()
                        .teamName(ts.teamName)
                        .played(ts.played)
                        .won(ts.won)
                        .drawn(ts.drawn)
                        .lost(ts.lost)
                        .goalsFor(ts.goalsFor)
                        .goalsAgainst(ts.goalsAgainst)
                        .goalDifference(ts.goalsFor - ts.goalsAgainst)
                        .points(ts.points)
                        .build())
                .sorted(Comparator.comparingInt(TournamentStandingsEntry::getPoints).reversed()
                        .thenComparingInt(TournamentStandingsEntry::getGoalDifference).reversed()
                        .thenComparingInt(TournamentStandingsEntry::getGoalsFor).reversed())
                .toList();
    }

    private TournamentResponse toTournamentResponse(Tournament tournament) {
        return TournamentResponse.builder()
                .id(tournament.getId())
                .name(tournament.getName())
                .season(tournament.getSeason())
                .status(tournament.getStatus().name())
                .startDate(tournament.getStartDate())
                .endDate(tournament.getEndDate())
                .build();
    }

    private static class TeamStats {
        String teamName;
        int played = 0;
        int won = 0;
        int drawn = 0;
        int lost = 0;
        int goalsFor = 0;
        int goalsAgainst = 0;
        int points = 0;

        TeamStats(String teamName) {
            this.teamName = teamName;
        }
    }
}