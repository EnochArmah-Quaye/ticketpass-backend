package com.ticketpass.ticketpass_api.dto;

import java.util.UUID;
import com.ticketpass.ticketpass_api.enums.TicketStatus;

public record TicketSummary(UUID id, UUID eventId,
                            String ticketType,
                            String holderName,
                            TicketStatus status) {}
