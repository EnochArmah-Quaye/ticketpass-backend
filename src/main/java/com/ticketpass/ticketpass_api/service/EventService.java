package com.ticketpass.ticketpass_api.service;

import java.time.Instant;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ticketpass.ticketpass_api.common.error.ApiException;
import com.ticketpass.ticketpass_api.common.error.ErrorCode;
import com.ticketpass.ticketpass_api.dto.CreateEventRequest;
import com.ticketpass.ticketpass_api.entity.Event;
import com.ticketpass.ticketpass_api.repository.EventRepository;
import com.ticketpass.ticketpass_api.dto.EventResponse;
import com.ticketpass.ticketpass_api.enums.EventStatus;
import com.ticketpass.ticketpass_api.common.util.Slugs;
import com.ticketpass.ticketpass_api.dto.UpdateEventRequest;
import com.ticketpass.ticketpass_api.repository.TicketTypeRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository events;
    private final TicketTypeRepository ticketTypes;

    @Transactional
    public EventResponse create(UUID organizerId, CreateEventRequest r) {
        for (int attempt = 0; attempt < 5; attempt++) {
            Event e = new Event();
            e.setOrganizerId(organizerId);
            apply(e, r.title(), r.description(), r.venue(), r.city(), r.startsAt(), r.endsAt());
            e.setSlug(Slugs.from(r.title()));
            try {
                return EventResponse.from(events.saveAndFlush(e));
            } catch (DataIntegrityViolationException dup) { /* slug collision: loop and regenerate */ }
        }
        throw new ApiException(ErrorCode.CONFLICT, "Could not allocate a unique event URL, please retry");
    }

    @Transactional
    public EventResponse update(UUID organizerId, UUID eventId, UpdateEventRequest r) {
        Event e = requireOwned(eventId, organizerId);
        if (e.getStatus() == EventStatus.CANCELLED || e.getStatus() == EventStatus.ENDED)
            throw new ApiException(ErrorCode.CONFLICT, "A " + e.getStatus() + " event cannot be edited");
        apply(e, r.title(), r.description(), r.venue(), r.city(), r.startsAt(), r.endsAt());
        return EventResponse.from(e); // dirty checking flushes on commit
    }

    @Transactional(readOnly = true)
    public Page<EventResponse> listMine(UUID organizerId, Pageable p) {
        return events.findByOrganizerIdOrderByStartsAtDesc(organizerId, p).map(EventResponse::from);
    }

    @Transactional
    public EventResponse publish(UUID organizerId, UUID eventId) {
        Event e = requireOwned(eventId, organizerId);
        if (!e.getStatus().canTransitionTo(EventStatus.PUBLISHED)) {
            throw new ApiException(ErrorCode.CONFLICT, "Only a draft event can be published"); }
        if (ticketTypes.countByEventId(eventId) == 0) {
            throw new ApiException(ErrorCode.CONFLICT, "Add at least one ticket type before publishing"); }
        if (!e.getEndsAt().isAfter(Instant.now())) {
            throw new ApiException(ErrorCode.CONFLICT, "Event has already ended"); }
        e.setStatus(EventStatus.PUBLISHED);
        return EventResponse.from(e);
    }

    public Event requireOwned(UUID eventId, UUID organizerId) {
        return events.findByIdAndOrganizerId(eventId, organizerId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Event not found"));
    }

    private void apply(Event e, String title, String desc, String venue, String city, Instant s, Instant en){
        e.setTitle(title.trim()); e.setDescription(desc == null ? null : desc.trim());
        e.setVenue(venue.trim()); e.setCity(city.trim()); e.setStartsAt(s); e.setEndsAt(en);
    }
}
