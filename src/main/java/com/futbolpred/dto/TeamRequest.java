package com.futbolpred.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TeamRequest {

    @NotBlank(message = "Team name is required")
    @Size(max = 100, message = "Team name must be at most 100 characters")
    private String name;

    @NotBlank(message = "Short name is required")
    @Size(max = 10, message = "Short name must be at most 10 characters")
    private String shortName;

    private String logoUrl;
}