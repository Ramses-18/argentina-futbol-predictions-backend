package com.futbolpred.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MatchRequest {

    @NotNull(message = "Tournament ID is required")
    private UUID tournamentId;

    @NotNull(message = "Home team ID is required")
    private UUID homeTeamId;

    @NotNull(message = "Away team ID is required")
    private UUID awayTeamId;

    @NotNull(message = "Match date is required")
    private LocalDateTime matchDate;

    @NotNull(message = "Round number is required")
    private Integer roundNumber;
}