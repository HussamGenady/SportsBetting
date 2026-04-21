package com.sporty.betting.service;

import com.sporty.betting.dto.EventOutcomeMessage;

public interface BetSettlementService {

    /**
     * Finds all PENDING bets for the event, resolves WON / LOST per bet,
     * persists the updated status, and dispatches each bet to RocketMQ.
     */
    void settleByOutcome(EventOutcomeMessage outcome);
}
