package com.sporty.betting.rocketmq;

import com.sporty.betting.dto.BetSettlementMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class BetSettlementConsumer {

    /**
     * MOCK RocketMQ consumer.
     *
     * In a real implementation this would be annotated with
     * @RocketMQMessageListener and receive messages from the broker.
     * Here it is called directly by the producer to simulate the consumption.
     */
    public void consume(BetSettlementMessage message) {
        log.info("""
                [ROCKETMQ-CONSUMER] ✅ Bet settled
                  ├─ betId         : {}
                  ├─ userId        : {}
                  ├─ eventId       : {}
                  ├─ eventWinnerId : {}
                  ├─ betAmount     : {}
                  └─ result        : {}
                """,
                message.getBetId(),
                message.getUserId(),
                message.getEventId(),
                message.getEventWinnerId(),
                message.getBetAmount(),
                message.getResult());
    }
}
