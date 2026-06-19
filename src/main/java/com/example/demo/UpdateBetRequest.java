package com.example.demo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateBetRequest {

    @NotNull(message = "betType is required")
    private BetType betType;

    // Only required when betType == CUSTOM
    private String customText;

    @NotNull(message = "amount is required")
    private BigDecimal amount;
}
