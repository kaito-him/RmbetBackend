package com.example.demo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ResolveBetRequest {

    @NotNull(message = "status is required (WON or LOST)")
    private BetStatus status;

    // Required when status = WON, must be null when status = LOST.
    // The service enforces this; the DTO leaves it nullable.
    private BigDecimal gain;
}
