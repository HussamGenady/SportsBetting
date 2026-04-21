package com.sporty.betting;

import com.sporty.betting.dto.EventOutcomeMessage;
import com.sporty.betting.entity.Bet;
import com.sporty.betting.enums.BetStatus;
import com.sporty.betting.repository.BetRepository;
import com.sporty.betting.rocketmq.BetSettlementProducer;
import com.sporty.betting.service.impl.BetSettlementServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BetSettlementServiceTest {

    @Mock
    private BetRepository betRepository;

    @Mock
    private BetSettlementProducer betSettlementProducer;

    @InjectMocks
    private BetSettlementServiceImpl betSettlementService;

    private Bet winningBet;
    private Bet losingBet;

    @BeforeEach
    void setUp() {
        winningBet = Bet.builder()
                .userId("user-001")
                .eventId("EVT-001")
                .eventMarketId("MKT-001")
                .eventWinnerId("TEAM-MCI")       // matches outcome
                .betAmount(new BigDecimal("100.00"))
                .build();

        losingBet = Bet.builder()
                .userId("user-002")
                .eventId("EVT-001")
                .eventMarketId("MKT-001")
                .eventWinnerId("TEAM-ARS")       // does NOT match outcome
                .betAmount(new BigDecimal("50.00"))
                .build();
    }

    @Test
    void settleByOutcome_shouldMarkWinningBetAsWon() {
        EventOutcomeMessage outcome =
                new EventOutcomeMessage("EVT-001", "Man City vs Arsenal", "TEAM-MCI");

        when(betRepository.findByEventIdAndStatus("EVT-001", BetStatus.PENDING))
                .thenReturn(List.of(winningBet, losingBet));
        when(betRepository.save(any(Bet.class))).thenAnswer(inv -> inv.getArgument(0));

        betSettlementService.settleByOutcome(outcome);

        assertThat(winningBet.getStatus()).isEqualTo(BetStatus.WON);
        assertThat(losingBet.getStatus()).isEqualTo(BetStatus.LOST);
        assertThat(winningBet.getSettledAt()).isNotNull();
        assertThat(losingBet.getSettledAt()).isNotNull();
    }

    @Test
    void settleByOutcome_shouldSendSettlementMessageForEachBet() {
        EventOutcomeMessage outcome =
                new EventOutcomeMessage("EVT-001", "Man City vs Arsenal", "TEAM-MCI");

        when(betRepository.findByEventIdAndStatus("EVT-001", BetStatus.PENDING))
                .thenReturn(List.of(winningBet, losingBet));
        when(betRepository.save(any(Bet.class))).thenAnswer(inv -> inv.getArgument(0));

        betSettlementService.settleByOutcome(outcome);

        verify(betSettlementProducer, times(2)).send(any());
    }

    @Test
    void settleByOutcome_shouldDoNothingWhenNoPendingBets() {
        EventOutcomeMessage outcome =
                new EventOutcomeMessage("EVT-999", "Unknown Event", "TEAM-X");

        when(betRepository.findByEventIdAndStatus("EVT-999", BetStatus.PENDING))
                .thenReturn(List.of());

        betSettlementService.settleByOutcome(outcome);

        verify(betRepository, never()).save(any());
        verify(betSettlementProducer, never()).send(any());
    }

    @Test
    void settleByOutcome_settlementMessageShouldCarryCorrectResult() {
        EventOutcomeMessage outcome =
                new EventOutcomeMessage("EVT-001", "Man City vs Arsenal", "TEAM-MCI");

        when(betRepository.findByEventIdAndStatus("EVT-001", BetStatus.PENDING))
                .thenReturn(List.of(winningBet));
        when(betRepository.save(any(Bet.class))).thenAnswer(inv -> inv.getArgument(0));

        betSettlementService.settleByOutcome(outcome);

        ArgumentCaptor<com.sporty.betting.dto.BetSettlementMessage> captor =
                ArgumentCaptor.forClass(com.sporty.betting.dto.BetSettlementMessage.class);
        verify(betSettlementProducer).send(captor.capture());

        assertThat(captor.getValue().getResult()).isEqualTo(BetStatus.WON);
        assertThat(captor.getValue().getUserId()).isEqualTo("user-001");
        assertThat(captor.getValue().getEventId()).isEqualTo("EVT-001");
    }
}
