package com.example.demo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BetResponse {

    private Long id;
    private String username;
    private BetType betType;
    private String customText;
    private BigDecimal amount;
    private BetStatus status;
    private BigDecimal gain;
    private OffsetDateTime createdAt;
}
