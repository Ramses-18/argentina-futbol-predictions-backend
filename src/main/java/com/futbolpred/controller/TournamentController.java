package com.futbolpred.controller;

import com.futbolpred.dto.TournamentResponse;
import com.futbolpred.dto.TournamentStandingsEntry;
import com.futbolpred.service.TournamentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tournaments")
@RequiredArgsConstructor
public class TournamentController {

    private final TournamentService tournamentService;

    @GetMapping
    public ResponseEntity<List<TournamentResponse>> getTournaments() {
        List<TournamentResponse> tournaments = tournamentService.getTournaments();
        return ResponseEntity.ok(tournaments);
    }

    @GetMapping("/{id}/standings")
    public ResponseEntity<List<TournamentStandingsEntry>> getTournamentStandings(@PathVariable UUID id) {
        List<TournamentStandingsEntry> standings = tournamentService.getTournamentStandings(id);
        return ResponseEntity.ok(standings);
    }
}