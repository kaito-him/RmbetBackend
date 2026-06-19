package com.example.demo;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stats")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    /**
     * GET /api/stats/user/{userId}
     * Returns aggregated stats for one user — powers the home page dashboard.
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<UserStats> getStatsForUser(@PathVariable Long userId) {
        return ResponseEntity.ok(statsService.getStatsForUser(userId));
    }

    /**
     * GET /api/stats/rivalry
     * Returns stats for all users — powers the split-screen rivalry page.
     * Frontend determines who's "ahead" by comparing netProfit.
     */
    @GetMapping("/rivalry")
    public ResponseEntity<List<UserStats>> getRivalryStats() {
        return ResponseEntity.ok(statsService.getStatsForAllUsers());
    }
}
