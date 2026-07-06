package com.futbolpred.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaderboardEntry {

    private String username;
    private Integer totalPoints;
    private Long correctResults;
    private Long exactResults;
    private Long totalPredictions;
}