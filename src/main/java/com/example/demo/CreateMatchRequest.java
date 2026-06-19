package com.example.demo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateMatchRequest {

    private Long createdBy;

    @NotBlank(message = "teamA must not be blank")
    private String teamA;

    @NotBlank(message = "teamB must not be blank")
    private String teamB;

    @NotNull(message = "matchDatetime is required")
    private LocalDateTime matchDatetime;
}
