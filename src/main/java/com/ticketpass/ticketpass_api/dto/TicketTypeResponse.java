package com.ticketpass.ticketpass_api.dto;

import java.time.Instant;
import java.util.UUID;
import com.ticketpass.ticketpass_api.entity.TicketType;

public record TicketTypeResponse(UUID id,
                                 String name, long pricePesewas,
                                 int quantityTotal, int quantitySold,
                                 Instant salesStart, Instant salesEnd) {

    public static TicketTypeResponse from(TicketType t) {
        return new TicketTypeResponse(t.getId(), t.getName(),
                t.getPricePesewas(), t.getQuantityTotal(),
                t.getQuantitySold(), t.getSalesStart(), t.getSalesEnd());
    }
}
