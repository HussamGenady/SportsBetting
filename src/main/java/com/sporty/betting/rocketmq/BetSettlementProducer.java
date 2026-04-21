package com.sporty.betting.rocketmq;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sporty.betting.dto.BetSettlementMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class BetSettlementProducer {

    private final ObjectMapper objectMapper;
    private final BetSettlementConsumer betSettlementConsumer;

    @Value("${app.rocketmq.topics.bet-settlements}")
    private String betSettlementsTopic;

    /**
     * MOCK RocketMQ producer.
     *
     * In a real implementation this would use RocketMQ's DefaultMQProducer
     * to send a message to the bet-settlements topic. Here we log the payload
     * (as required by the assignment conditions) and then directly invoke the
     * consumer to simulate the async delivery.
     */
    public void send(BetSettlementMessage message) {
        try {
            String payload = objectMapper.writeValueAsString(message);
            log.info("[ROCKETMQ-PRODUCER] → topic: {} | payload: {}",
                    betSettlementsTopic, payload);

            // Simulate async delivery to the consumer
            betSettlementConsumer.consume(message);

        } catch (JsonProcessingException e) {
            log.error("[ROCKETMQ-PRODUCER] Failed to serialize BetSettlementMessage: {}",
                    e.getMessage());
        }
    }
}
