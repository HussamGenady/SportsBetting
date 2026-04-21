package com.sporty.betting.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventOutcomeRequest {

    @NotBlank(message = "eventId is required")
    private String eventId;

    @NotBlank(message = "eventName is required")
    private String eventName;

    @NotBlank(message = "eventWinnerId is required")
    private String eventWinnerId;
}
