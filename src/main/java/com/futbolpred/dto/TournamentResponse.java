package com.futbolpred.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TournamentResponse {

    private UUID id;
    private String name;
    private String season;
    private String status;
    private LocalDate startDate;
    private LocalDate endDate;
}