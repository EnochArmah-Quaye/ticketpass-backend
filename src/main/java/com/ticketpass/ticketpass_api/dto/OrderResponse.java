package com.ticketpass.ticketpass_api.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import com.ticketpass.ticketpass_api.enums.OrderStatus;

public record OrderResponse(UUID id, OrderStatus status,
                            long totalPesewas,
                            String currency,
                            Instant expiresAt,
                            String paymentUrl,
                            List<OrderLine> items,
                            List<TicketSummary> tickets) {
}
