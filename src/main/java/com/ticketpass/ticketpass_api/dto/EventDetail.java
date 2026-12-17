package com.ticketpass.ticketpass_api.dto;

import java.util.List;

public record EventDetail(EventResponse event, List<TicketTypePublic> ticketTypes) {
}
