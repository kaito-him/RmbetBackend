package com.example.demo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserStats {

    private Long userId;
    private String username;

    /** Count of ALL bets (PENDING + WON + LOST) */
    private int numberOfBets;

    /** Sum of amount for ALL bets regardless of status */
    private BigDecimal totalBetAmount;

    /** Sum of gain for WON bets only */
    private BigDecimal totalGain;

    /** Sum of amount for LOST bets only */
    private BigDecimal totalLost;

    /** totalGain - totalLost */
    private BigDecimal netProfit;
}
