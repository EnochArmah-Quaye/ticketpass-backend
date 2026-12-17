package com.ticketpass.ticketpass_api.dto;

import java.time.Instant;
import java.util.UUID;

public record TicketTypePublic(UUID id, String name, long pricePesewas,
                               int available, boolean onSale, Instant salesStart,
                               Instant salesEnd) {}
