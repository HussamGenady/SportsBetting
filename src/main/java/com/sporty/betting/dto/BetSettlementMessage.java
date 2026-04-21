package com.sporty.betting.dto;

import com.sporty.betting.enums.BetStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BetSettlementMessage {

    private UUID betId;
    private String userId;
    private String eventId;
    private String eventWinnerId;
    private BigDecimal betAmount;

    /**
     * WON if the user's predicted winner matches the actual event winner,
     * LOST otherwise.
     */
    private BetStatus result;
}
