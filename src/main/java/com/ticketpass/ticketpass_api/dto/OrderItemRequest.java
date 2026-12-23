package com.ticketpass.ticketpass_api.dto;

import java.util.UUID;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OrderItemRequest(@NotNull UUID ticketTypeId,
                               @Min(1) @Max(20) int quantity) {
}
