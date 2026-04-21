package com.sporty.betting.controller;

import com.sporty.betting.dto.BetRequest;
import com.sporty.betting.dto.BetResponse;
import com.sporty.betting.service.BetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/bets")
@RequiredArgsConstructor
public class BetController {

    private final BetService betService;

    /**
     * POST /api/bets
     * Place a new bet. Returns the created bet with status PENDING.
     *
     * Request body:
     * {
     *   "userId":        "user-010",
     *   "eventId":       "EVT-001",
     *   "eventMarketId": "MKT-MATCH-WINNER",
     *   "eventWinnerId": "TEAM-MCI",
     *   "betAmount":     150.00
     * }
     */
    @PostMapping
    public ResponseEntity<BetResponse> placeBet(@Valid @RequestBody BetRequest request) {
        log.info("➡️  POST /api/bets | userId={} eventId={}", request.getUserId(), request.getEventId());
        BetResponse response = betService.placeBet(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/bets
     * Returns all bets with their current settlement status.
     * Useful for verifying the full flow end-to-end.
     */
    @GetMapping
    public ResponseEntity<List<BetResponse>> getAllBets() {
        log.info("➡️  GET /api/bets");
        return ResponseEntity.ok(betService.getAllBets());
    }

    /**
     * GET /api/bets/{betId}
     * Returns a single bet by ID.
     */
    @GetMapping("/{betId}")
    public ResponseEntity<BetResponse> getBetById(@PathVariable UUID betId) {
        log.info("➡️  GET /api/bets/{}", betId);
        return ResponseEntity.ok(betService.getBetById(betId));
    }
}
