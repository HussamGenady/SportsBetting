package com.sporty.betting.kafka;

import com.sporty.betting.dto.EventOutcomeMessage;
import com.sporty.betting.service.BetSettlementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class EventOutcomeConsumer {

    private final BetSettlementService betSettlementService;

    /**
     * Listens to the event-outcomes topic and triggers bet settlement.
     *
     * containerFactory explicitly references the bean defined in KafkaConfig
     * so deserialization into EventOutcomeMessage is guaranteed.
     */
    @KafkaListener(
            topics = "${app.kafka.topics.event-outcomes}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void listen(ConsumerRecord<String, EventOutcomeMessage> record) {
        log.info("[KAFKA-CONSUMER] ⬇️  Received message | topic={} partition={} offset={} key={}",
                record.topic(),
                record.partition(),
                record.offset(),
                record.key());

        EventOutcomeMessage outcome = record.value();
        log.debug("[KAFKA-CONSUMER] Payload: eventId={} eventName={} winnerId={}",
                outcome.getEventId(), outcome.getEventName(), outcome.getEventWinnerId());

        betSettlementService.settleByOutcome(outcome);
    }
}
