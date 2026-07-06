package com.futbolpred.controller;

import com.futbolpred.dto.MatchRequest;
import com.futbolpred.dto.MatchResponse;
import com.futbolpred.dto.MatchResultRequest;
import com.futbolpred.service.MatchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
public class MatchController {

    private final MatchService matchService;

    @GetMapping
    public ResponseEntity<List<MatchResponse>> getMatches(
            @RequestParam(required = false) UUID tournamentId,
            @RequestParam(required = false) Integer round,
            @RequestParam(required = false) String status) {
        List<MatchResponse> matches = matchService.getMatches(tournamentId, round, status);
        return ResponseEntity.ok(matches);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MatchResponse> getMatch(@PathVariable UUID id) {
        MatchResponse match = matchService.getMatch(id);
        return ResponseEntity.ok(match);
    }

    @PostMapping
    public ResponseEntity<MatchResponse> createMatch(@Valid @RequestBody MatchRequest request) {
        MatchResponse match = matchService.createMatch(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(match);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MatchResponse> updateMatch(@PathVariable UUID id, @Valid @RequestBody MatchRequest request) {
        MatchResponse match = matchService.updateMatch(id, request);
        return ResponseEntity.ok(match);
    }

    @PutMapping("/{id}/result")
    public ResponseEntity<MatchResponse> setMatchResult(
            @PathVariable UUID id,
            @Valid @RequestBody MatchResultRequest request) {
        MatchResponse match = matchService.setMatchResult(id, request);
        return ResponseEntity.ok(match);
    }
}