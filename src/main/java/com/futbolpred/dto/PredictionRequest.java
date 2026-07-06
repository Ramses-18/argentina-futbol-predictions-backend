package com.futbolpred.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PredictionRequest {

    @NotNull(message = "Match ID is required")
    private UUID matchId;

    @NotNull(message = "Predicted home score is required")
    @Min(value = 0, message = "Score must be non-negative")
    @Max(value = 99, message = "Score must be at most 99")
    private Integer predictedHomeScore;

    @NotNull(message = "Predicted away score is required")
    @Min(value = 0, message = "Score must be non-negative")
    @Max(value = 99, message = "Score must be at most 99")
    private Integer predictedAwayScore;
}