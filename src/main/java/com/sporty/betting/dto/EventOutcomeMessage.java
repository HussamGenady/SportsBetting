package com.sporty.betting.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventOutcomeMessage {

    private String eventId;
    private String eventName;
    private String eventWinnerId;
}
