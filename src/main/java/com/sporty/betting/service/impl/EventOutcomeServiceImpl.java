package com.sporty.betting.service.impl;

import com.sporty.betting.dto.EventOutcomeMessage;
import com.sporty.betting.dto.EventOutcomeRequest;
import com.sporty.betting.kafka.EventOutcomeProducer;
import com.sporty.betting.service.EventOutcomeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EventOutcomeServiceImpl implements EventOutcomeService {

    private final EventOutcomeProducer eventOutcomeProducer;

    /**
     * Converts the REST request into a Kafka message and publishes it.
     */
    @Override
    public void publishOutcome(EventOutcomeRequest request) {
        log.info("📣 Publishing event outcome: eventId={} winner={}",
                request.getEventId(), request.getEventWinnerId());

        EventOutcomeMessage message = new EventOutcomeMessage(
                request.getEventId(),
                request.getEventName(),
                request.getEventWinnerId()
        );

        eventOutcomeProducer.publish(message);
    }
}
