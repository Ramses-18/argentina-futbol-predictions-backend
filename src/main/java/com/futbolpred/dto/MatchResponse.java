package com.futbolpred.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchResponse {

    private UUID id;
    private String tournamentName;
    private String homeTeamName;
    private String homeTeamShortName;
    private String awayTeamName;
    private String awayTeamShortName;
    private LocalDateTime matchDate;
    private Integer homeScore;
    private Integer awayScore;
    private String status;
    private Integer roundNumber;
}