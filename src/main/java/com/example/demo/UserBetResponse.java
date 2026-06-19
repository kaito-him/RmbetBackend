package com.example.demo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * DTO returned by GET /api/bets/user/{userId}.
 * Avoids serialising lazy Hibernate proxies by eagerly copying
 * all fields — including the nested match summary — at the service layer.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserBetResponse {

    private Long id;
    private BetType betType;
    private String customText;
    private BigDecimal amount;
    private BetStatus status;
    private BigDecimal gain;
    private OffsetDateTime createdAt;

    /** Flattened match info so the frontend can link to the match detail page. */
    private MatchSummary match;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MatchSummary {
        private Long id;
        private String teamA;
        private String teamB;
    }
}
