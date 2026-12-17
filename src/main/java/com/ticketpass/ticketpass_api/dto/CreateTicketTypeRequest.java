package com.ticketpass.ticketpass_api.dto;

import java.time.Instant;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateTicketTypeRequest(@NotBlank @Size(max = 80) String name,
                                      @Positive long pricePesewas,
                                      @Min(1) @Max(100000) int quantityTotal,
                                      @NotNull Instant salesStart,
                                      @NotNull Instant salesEnd) {}
