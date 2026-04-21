package com.sporty.betting.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BetRequest {

    @NotBlank(message = "userId is required")
    private String userId;

    @NotBlank(message = "eventId is required")
    private String eventId;

    @NotBlank(message = "eventMarketId is required")
    private String eventMarketId;

    @NotBlank(message = "eventWinnerId is required")
    private String eventWinnerId;

    @NotNull(message = "betAmount is required")
    @DecimalMin(value = "0.01", message = "betAmount must be greater than 0")
    private BigDecimal betAmount;
}
