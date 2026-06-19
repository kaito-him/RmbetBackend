package com.example.demo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BetRepository extends JpaRepository<Bet, Long> {

    List<Bet> findByMatchId(Long matchId);

    List<Bet> findByUserId(Long userId);

    boolean existsByMatchId(Long matchId);
}
