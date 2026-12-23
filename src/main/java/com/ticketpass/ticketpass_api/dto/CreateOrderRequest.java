package com.ticketpass.ticketpass_api.dto;

import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record CreateOrderRequest(@NotEmpty @Size(max = 10) List<@Valid OrderItemRequest> items) {}
