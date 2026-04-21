package com.sporty.betting.service.impl;

import com.sporty.betting.dto.BetSettlementMessage;
import com.sporty.betting.dto.EventOutcomeMessage;
import com.sporty.betting.entity.Bet;
import com.sporty.betting.enums.BetStatus;
import com.sporty.betting.repository.BetRepository;
import com.sporty.betting.rocketmq.BetSettlementProducer;
import com.sporty.betting.service.BetSettlementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BetSettlementServiceImpl implements BetSettlementService {

    private final BetRepository betRepository;
    private final BetSettlementProducer betSettlementProducer;

    /**
     * Entry point called by the Kafka consumer when an event outcome arrives.
     *
     * 1. Find all PENDING bets for the given event.
     * 2. Determine WON / LOST by comparing predicted vs actual winner.
     * 3. Persist the updated status.
     * 4. Send each bet to RocketMQ for downstream settlement processing.
     */
    @Override
    @Transactional
    public void settleByOutcome(EventOutcomeMessage outcome) {
        log.info("⚡ Processing outcome for eventId={} winner={}",
                outcome.getEventId(), outcome.getEventWinnerId());

        List<Bet> pendingBets = betRepository.findByEventIdAndStatus(
                outcome.getEventId(), BetStatus.PENDING);

        if (pendingBets.isEmpty()) {
            log.warn("⚠️  No PENDING bets found for eventId={}", outcome.getEventId());
            return;
        }

        log.info("🔍 Found {} PENDING bet(s) for eventId={}",
                pendingBets.size(), outcome.getEventId());

        for (Bet bet : pendingBets) {
            BetStatus result = determineResult(bet, outcome);
            bet.setStatus(result);
            bet.setSettledAt(LocalDateTime.now());
            betRepository.save(bet);

            log.debug("💰 Bet {} → {} (user={}, predicted={}, actual={})",
                    bet.getBetId(), result,
                    bet.getUserId(), bet.getEventWinnerId(), outcome.getEventWinnerId());

            BetSettlementMessage settlementMessage = BetSettlementMessage.builder()
                    .betId(bet.getBetId())
                    .userId(bet.getUserId())
                    .eventId(bet.getEventId())
                    .eventWinnerId(outcome.getEventWinnerId())
                    .betAmount(bet.getBetAmount())
                    .result(result)
                    .build();

            betSettlementProducer.send(settlementMessage);
        }

        log.info("✅ Settlement complete for eventId={}: {} bet(s) processed.",
                outcome.getEventId(), pendingBets.size());
    }

    /**
     * A bet is WON if the user's predicted winner matches the actual event winner.
     */
    private BetStatus determineResult(Bet bet, EventOutcomeMessage outcome) {
        return bet.getEventWinnerId().equals(outcome.getEventWinnerId())
                ? BetStatus.WON
                : BetStatus.LOST;
    }
}
