package com.example.demo;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bets")
@CrossOrigin(origins = "*")
public class BetController {

    private final BetService betService;

    public BetController(BetService betService) {
        this.betService = betService;
    }

    // POST /api/bets — place a new bet
    @PostMapping
    public ResponseEntity<Bet> createBet(@Valid @RequestBody CreateBetRequest request) {
        return ResponseEntity.status(201).body(betService.createBet(request));
    }

    // PUT /api/bets/{id}?userId={userId} — edit a pending bet
    @PutMapping("/{id}")
    public ResponseEntity<Bet> updateBet(
            @PathVariable Long id,
            @RequestParam Long userId,
            @Valid @RequestBody UpdateBetRequest request) {
        return ResponseEntity.ok(betService.updateBet(id, userId, request));
    }

    // DELETE /api/bets/{id}?userId={userId} — delete a pending bet
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBet(
            @PathVariable Long id,
            @RequestParam Long userId) {
        betService.deleteBet(id, userId);
        return ResponseEntity.noContent().build();
    }

    // PUT /api/bets/{id}/resolve?userId={userId} — resolve a bet (WON or LOST)
    @PutMapping("/{id}/resolve")
    public ResponseEntity<Bet> resolveBet(
            @PathVariable Long id,
            @RequestParam Long userId,
            @Valid @RequestBody ResolveBetRequest request) {
        return ResponseEntity.ok(betService.resolveBet(id, userId, request));
    }

    // GET /api/bets/match/{matchId} — all bets for a match with bettor username
    @GetMapping("/match/{matchId}")
    public ResponseEntity<List<BetResponse>> getBetsByMatch(@PathVariable Long matchId) {
        return ResponseEntity.ok(betService.getBetsByMatch(matchId));
    }

    // GET /api/bets/user/{userId} — all bets placed by a user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<UserBetResponse>> getBetsByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(betService.getBetsByUser(userId));
    }
}
