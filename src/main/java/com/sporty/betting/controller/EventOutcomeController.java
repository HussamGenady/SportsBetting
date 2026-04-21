package com.sporty.betting.controller;

import com.sporty.betting.dto.EventOutcomeRequest;
import com.sporty.betting.service.EventOutcomeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventOutcomeController {

    private final EventOutcomeService eventOutcomeService;

    /**
     * POST /api/events/outcome
     *
     * Accepts an event outcome and publishes it to the event-outcomes Kafka topic.
     * The Kafka consumer then picks it up and triggers bet settlement.
     *
     * Request body:
     * {
     *   "eventId":       "EVT-001",
     *   "eventName":     "Man City vs Arsenal",
     *   "eventWinnerId": "TEAM-MCI"
     * }
     */
    @PostMapping("/outcome")
    public ResponseEntity<Map<String, String>> publishOutcome(
            @Valid @RequestBody EventOutcomeRequest request) {

        log.info("➡️  POST /api/events/outcome | eventId={}", request.getEventId());
        eventOutcomeService.publishOutcome(request);

        return ResponseEntity.accepted().body(Map.of(
                "status", "accepted",
                "message", "Event outcome published to Kafka. Bets will be settled shortly.",
                "eventId", request.getEventId(),
                "eventWinnerId", request.getEventWinnerId()
        ));
    }
}
