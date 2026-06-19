package com.example.demo;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BetService {

    private static final BigDecimal MIN_AMOUNT = new BigDecimal("0.5");
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("5.0");

    private final BetRepository betRepository;
    private final MatchRepository matchRepository;
    private final UserRepository userRepository;

    public BetService(BetRepository betRepository,
                      MatchRepository matchRepository,
                      UserRepository userRepository) {
        this.betRepository = betRepository;
        this.matchRepository = matchRepository;
        this.userRepository = userRepository;
    }

    // -----------------------------------------------------------------------
    // Create
    // -----------------------------------------------------------------------

    public Bet createBet(CreateBetRequest request) {
        validateAmount(request.getAmount());
        validateCustomText(request.getBetType(), request.getCustomText());

        Match match = requireMatch(request.getMatchId());
        requireMatchNotStarted(match);

        Bet bet = new Bet();
        bet.setMatch(match);
        bet.setUserId(request.getUserId());
        bet.setBetType(request.getBetType());
        bet.setAmount(request.getAmount());
        bet.setCustomText(request.getBetType() == BetType.CUSTOM ? request.getCustomText() : null);

        return betRepository.save(bet);
    }

    // -----------------------------------------------------------------------
    // Edit
    // -----------------------------------------------------------------------

    public Bet updateBet(Long betId, Long requestingUserId, UpdateBetRequest request) {
        Bet bet = requireBet(betId);

        requireOwner(bet, requestingUserId, "You can only edit your own bets");
        requirePending(bet, "Cannot edit a resolved bet");

        validateAmount(request.getAmount());
        validateCustomText(request.getBetType(), request.getCustomText());

        /*
         * ASSUMPTION: we intentionally do NOT re-check whether the match has
         * already started here. A user should be able to adjust their pending bet
         * right up until — and even briefly past — kick-off, because the bet was
         * already accepted before the match began. The status check above is the
         * real guard: once the bet is resolved (WON/LOST) editing is blocked.
         * If the product requirement changes to hard-block edits after kick-off,
         * uncomment the line below:
         *
         *   requireMatchNotStarted(bet.getMatch());
         */

        bet.setBetType(request.getBetType());
        bet.setAmount(request.getAmount());
        bet.setCustomText(request.getBetType() == BetType.CUSTOM ? request.getCustomText() : null);

        return betRepository.save(bet);
    }

    // -----------------------------------------------------------------------
    // Delete
    // -----------------------------------------------------------------------

    public void deleteBet(Long betId, Long requestingUserId) {
        Bet bet = requireBet(betId);

        requireOwner(bet, requestingUserId, "You can only delete your own bets");
        requirePending(bet, "Cannot delete a resolved bet");

        betRepository.delete(bet);
    }

    // -----------------------------------------------------------------------
    // Resolve
    // -----------------------------------------------------------------------

    public Bet resolveBet(Long betId, Long requestingUserId, ResolveBetRequest request) {
        Bet bet = requireBet(betId);

        requireOwner(bet, requestingUserId, "You can only resolve your own bets");
        requirePending(bet, "Cannot re-resolve a bet that is already " + bet.getStatus());

        // Match must have already started before a bet can be resolved
        if (bet.getMatch().getMatchDatetime().isAfter(LocalDateTime.now())) {
            throw new BetOperationException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot resolve a bet before the match has started"
            );
        }

        if (request.getStatus() == BetStatus.PENDING) {
            throw new BetOperationException(
                    HttpStatus.BAD_REQUEST,
                    "Resolve status must be WON or LOST, not PENDING"
            );
        }

        if (request.getStatus() == BetStatus.WON) {
            if (request.getGain() == null || request.getGain().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BetOperationException(
                        HttpStatus.BAD_REQUEST,
                        "gain is required and must be > 0 when resolving as WON"
                );
            }
            bet.setGain(request.getGain());
        } else {
            // LOST — gain is always null
            bet.setGain(null);
        }

        bet.setStatus(request.getStatus());
        // updatedAt is refreshed automatically by @PreUpdate on save

        return betRepository.save(bet);
    }

    // -----------------------------------------------------------------------
    // Reads
    // -----------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<BetResponse> getBetsByMatch(Long matchId) {
        return betRepository.findByMatchId(matchId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UserBetResponse> getBetsByUser(Long userId) {
        return betRepository.findByUserId(userId)
                .stream()
                .map(this::toUserBetResponse)
                .collect(Collectors.toList());
    }

    // -----------------------------------------------------------------------
    // Shared validation helpers
    // -----------------------------------------------------------------------

    private void validateAmount(BigDecimal amount) {
        if (amount.compareTo(MIN_AMOUNT) < 0 || amount.compareTo(MAX_AMOUNT) > 0) {
            throw new BetOperationException(
                    HttpStatus.BAD_REQUEST,
                    "Bet amount must be between 0.5 and 5 DT"
            );
        }
    }

    private void validateCustomText(BetType betType, String customText) {
        if (betType == BetType.CUSTOM && (customText == null || customText.isBlank())) {
            throw new BetOperationException(
                    HttpStatus.BAD_REQUEST,
                    "customText is required when betType is CUSTOM"
            );
        }
    }

    private void requireMatchNotStarted(Match match) {
        if (match.getMatchDatetime().isBefore(LocalDateTime.now())) {
            throw new BetOperationException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot place a bet on a match that has already started"
            );
        }
    }

    private void requirePending(Bet bet, String message) {
        if (bet.getStatus() != BetStatus.PENDING) {
            throw new BetOperationException(HttpStatus.CONFLICT, message);
        }
    }

    private void requireOwner(Bet bet, Long requestingUserId, String message) {
        if (!bet.getUserId().equals(requestingUserId)) {
            throw new BetOperationException(HttpStatus.FORBIDDEN, message);
        }
    }

    private Match requireMatch(Long matchId) {
        return matchRepository.findById(matchId)
                .orElseThrow(() -> new BetOperationException(
                        HttpStatus.NOT_FOUND,
                        "Match not found with id: " + matchId
                ));
    }

    private Bet requireBet(Long betId) {
        return betRepository.findById(betId)
                .orElseThrow(() -> new BetOperationException(
                        HttpStatus.NOT_FOUND,
                        "Bet not found with id: " + betId
                ));
    }

    // -----------------------------------------------------------------------
    // Mapping
    // -----------------------------------------------------------------------

    private BetResponse toResponse(Bet bet) {
        String username = userRepository.findById(bet.getUserId())
                .map(User::getUsername)
                .orElse("unknown");

        return new BetResponse(
                bet.getId(),
                username,
                bet.getBetType(),
                bet.getCustomText(),
                bet.getAmount(),
                bet.getStatus(),
                bet.getGain(),
                bet.getCreatedAt()
        );
    }

    private UserBetResponse toUserBetResponse(Bet bet) {
        Match match = bet.getMatch();
        UserBetResponse.MatchSummary matchSummary = new UserBetResponse.MatchSummary(
                match.getId(),
                match.getTeamA(),
                match.getTeamB()
        );
        return new UserBetResponse(
                bet.getId(),
                bet.getBetType(),
                bet.getCustomText(),
                bet.getAmount(),
                bet.getStatus(),
                bet.getGain(),
                bet.getCreatedAt(),
                matchSummary
        );
    }
}
