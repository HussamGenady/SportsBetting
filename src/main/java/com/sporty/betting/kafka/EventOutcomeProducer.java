package com.sporty.betting.kafka;

import com.sporty.betting.dto.EventOutcomeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class EventOutcomeProducer {

    private final KafkaTemplate<String, EventOutcomeMessage> kafkaTemplate;

    @Value("${app.kafka.topics.event-outcomes}")
    private String eventOutcomesTopic;

    /**
     * Publishes an EventOutcomeMessage to the event-outcomes Kafka topic.
     * Uses the eventId as the message key so all outcomes for the same event
     * land on the same partition (ordering guarantee).
     */
    public void publish(EventOutcomeMessage message) {
        CompletableFuture<SendResult<String, EventOutcomeMessage>> future =
                kafkaTemplate.send(eventOutcomesTopic, message.getEventId(), message);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("[KAFKA-PRODUCER] ❌ Failed to publish event outcome for eventId={} : {}",
                        message.getEventId(), ex.getMessage());
            } else {
                log.info("[KAFKA-PRODUCER] ✅ Published to topic={} partition={} offset={} | eventId={}",
                        result.getRecordMetadata().topic(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset(),
                        message.getEventId());
            }
        });
    }
}
