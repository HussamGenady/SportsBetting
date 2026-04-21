package com.sporty.betting.service;

import com.sporty.betting.dto.EventOutcomeRequest;

public interface EventOutcomeService {

    /**
     * Converts the REST request into a Kafka message and publishes it
     * to the event-outcomes topic.
     */
    void publishOutcome(EventOutcomeRequest request);
}
