package com.example.demo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateBetRequest {

    @NotNull(message = "matchId is required")
    private Long matchId;

    @NotNull(message = "userId is required")
    private Long userId;

    @NotNull(message = "betType is required")
    private BetType betType;

    // Only required when betType == CUSTOM; ignored otherwise
    private String customText;

    @NotNull(message = "amount is required")
    private BigDecimal amount;
}
