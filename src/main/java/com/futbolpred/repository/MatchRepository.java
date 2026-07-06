package com.futbolpred.repository;

import com.futbolpred.model.Match;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MatchRepository extends JpaRepository<Match, UUID> {

    List<Match> findByTournamentId(UUID tournamentId);

    List<Match> findByTournamentIdAndRoundNumber(UUID tournamentId, Integer roundNumber);

    List<Match> findByStatus(Match.MatchStatus status);

    List<Match> findByMatchDateAfter(LocalDateTime dateTime);

    Optional<Match> findByIdAndTournamentId(UUID id, UUID tournamentId);

    List<Match> findByTournamentIdOrderByRoundNumberAscMatchDateAsc(UUID tournamentId);
}