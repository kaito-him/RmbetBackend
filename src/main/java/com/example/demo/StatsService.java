package com.example.demo;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatsService {

    private final BetRepository betRepository;
    private final UserRepository userRepository;

    /**
     * Computes aggregated stats for a single user.
     * numberOfBets and totalBetAmount include ALL bets (PENDING, WON, LOST).
     * totalGain sums the `gain` field of WON bets only.
     * totalLost sums the `amount` field of LOST bets only.
     */
    @Transactional(readOnly = true)
    public UserStats getStatsForUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        List<Bet> bets = betRepository.findByUserId(userId);

        int numberOfBets = bets.size();

        BigDecimal totalBetAmount = bets.stream()
                .map(b -> b.getAmount() != null ? b.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalGain = bets.stream()
                .filter(b -> BetStatus.WON.equals(b.getStatus()))
                .map(b -> b.getGain() != null ? b.getGain() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalLost = bets.stream()
                .filter(b -> BetStatus.LOST.equals(b.getStatus()))
                .map(b -> b.getAmount() != null ? b.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal netProfit = totalGain.subtract(totalLost);

        return new UserStats(userId, user.getUsername(), numberOfBets,
                totalBetAmount, totalGain, totalLost, netProfit);
    }

    /**
     * Returns stats for every user in the system.
     * With only two users this is fine; no pagination needed.
     */
    @Transactional(readOnly = true)
    public List<UserStats> getStatsForAllUsers() {
        return userRepository.findAll().stream()
                .map(user -> getStatsForUser(user.getUsersid()))
                .collect(Collectors.toList());
    }
}
