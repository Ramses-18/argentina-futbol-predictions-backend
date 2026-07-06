package com.futbolpred.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MatchResultRequest {

    @NotNull(message = "Home score is required")
    private Integer homeScore;

    @NotNull(message = "Away score is required")
    private Integer awayScore;
}