package com.futbolpred.dto;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PredictionResponse {

    private UUID id;
    private UUID matchId;
    private String homeTeamName;
    private String awayTeamName;
    private String matchDate;
    private Integer predictedHomeScore;
    private Integer predictedAwayScore;
    private Integer pointsEarned;
    private Integer actualHomeScore;
    private Integer actualAwayScore;
    private String matchStatus;
}