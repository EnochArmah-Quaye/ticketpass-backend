package com.ticketpass.ticketpass_api.dto;

import java.time.Instant;
import java.util.UUID;
import com.ticketpass.ticketpass_api.entity.Event;
import com.ticketpass.ticketpass_api.enums.EventStatus;

public record EventResponse(UUID id, String slug, String title,
                            String description, String venue, String city,
                            Instant startsAt, Instant endsAt,
                            EventStatus status) {

    public static EventResponse from(Event e) {
        return new EventResponse(e.getId(), e.getSlug(), e.getTitle(),
                e.getDescription(), e.getVenue(), e.getCity(),
                e.getStartsAt(), e.getEndsAt(), e.getStatus());
    }
}
