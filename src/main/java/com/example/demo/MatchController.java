package com.example.demo;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/matches")
@CrossOrigin(origins = "*")
public class MatchController {

    private final MatchRepository matchRepository;
    private final BetRepository betRepository;

    public MatchController(MatchRepository matchRepository, BetRepository betRepository) {
        this.matchRepository = matchRepository;
        this.betRepository = betRepository;
    }

    // POST /api/matches — create a new match
    @PostMapping
    public ResponseEntity<Match> createMatch(@Valid @RequestBody CreateMatchRequest request) {
        Match match = new Match();
        match.setCreatedBy(request.getCreatedBy());
        match.setTeamA(request.getTeamA());
        match.setTeamB(request.getTeamB());
        match.setMatchDatetime(request.getMatchDatetime());

        Match saved = matchRepository.save(match);
        return ResponseEntity.status(201).body(saved);
    }

    // GET /api/matches — all matches ordered by matchDatetime desc
    @GetMapping
    public ResponseEntity<List<Match>> getAllMatches() {
        return ResponseEntity.ok(matchRepository.findAllByOrderByMatchDatetimeDesc());
    }

    // GET /api/matches/{id} — single match or 404
    @GetMapping("/{id}")
    public ResponseEntity<Match> getMatch(@PathVariable Long id) {
        return matchRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE /api/matches/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMatch(@PathVariable Long id) {
        if (!matchRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        // Prevent deletion if any bets reference this match
        if (betRepository.existsByMatchId(id)) {
            return ResponseEntity.status(409).body(Map.of("error", "Cannot delete a match that has bets"));
        }

        matchRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
