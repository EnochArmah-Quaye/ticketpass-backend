package com.ticketpass.ticketpass_api.service;

import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ticketpass.ticketpass_api.common.error.ApiException;
import com.ticketpass.ticketpass_api.common.error.ErrorCode;
import com.ticketpass.ticketpass_api.dto.CreateTicketTypeRequest;
import com.ticketpass.ticketpass_api.dto.TicketTypeResponse;
import com.ticketpass.ticketpass_api.entity.Event;
import com.ticketpass.ticketpass_api.entity.TicketType;
import com.ticketpass.ticketpass_api.enums.EventStatus;
import com.ticketpass.ticketpass_api.repository.TicketTypeRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketTypeService {

    private final EventService events;
    private final TicketTypeRepository ticketTypes;

    @Transactional
    public TicketTypeResponse add(UUID organizerId, UUID eventId, CreateTicketTypeRequest r) {
        Event e = events.requireOwned(eventId, organizerId);
        if (e.getStatus() == EventStatus.CANCELLED || e.getStatus() == EventStatus.ENDED) {
            throw new ApiException(ErrorCode.CONFLICT, "A " + e.getStatus() +
                    " event cannot get new ticket types"); }
        if (!r.salesEnd().isAfter(r.salesStart())) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED, "salesEnd must be after salesStart"); }
        if (r.salesEnd().isAfter(e.getEndsAt())) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED, "Sales cannot end after the event ends"); }
        TicketType t = new TicketType();
        t.setEventId(eventId);
        t.setName(r.name().trim());
        t.setPricePesewas(r.pricePesewas());
        t.setQuantityTotal(r.quantityTotal());
        t.setSalesStart(r.salesStart());
        t.setSalesEnd(r.salesEnd());
        try { return TicketTypeResponse.from(ticketTypes.saveAndFlush(t)); }
        catch (DataIntegrityViolationException dup) {
            throw new ApiException(ErrorCode.CONFLICT,
                    "This event already has a ticket type with that name");}
    }
}
