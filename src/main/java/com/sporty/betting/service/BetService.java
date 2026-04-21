package com.sporty.betting.service;

import com.sporty.betting.dto.BetRequest;
import com.sporty.betting.dto.BetResponse;

import java.util.List;
import java.util.UUID;

public interface BetService {

    /**
     * Places a new bet and persists it with status PENDING.
     */
    BetResponse placeBet(BetRequest request);

    /**
     * Returns all bets with their current settlement status.
     */
    List<BetResponse> getAllBets();

    /**
     * Returns a single bet by its ID.
     *
     * @throws IllegalArgumentException if the bet does not exist
     */
    BetResponse getBetById(UUID betId);
}
