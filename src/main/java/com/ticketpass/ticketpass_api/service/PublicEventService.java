package com.ticketpass.ticketpass_api.service;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ticketpass.ticketpass_api.common.error.ApiException;
import com.ticketpass.ticketpass_api.common.error.ErrorCode;
import com.ticketpass.ticketpass_api.entity.Event;
import com.ticketpass.ticketpass_api.dto.EventDetail;
import com.ticketpass.ticketpass_api.repository.EventRepository;
import com.ticketpass.ticketpass_api.dto.EventResponse;
import com.ticketpass.ticketpass_api.enums.EventStatus;
import com.ticketpass.ticketpass_api.dto.TicketTypePublic;
import com.ticketpass.ticketpass_api.repository.TicketTypeRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PublicEventService {

    private static final Instant FAR_PAST = Instant.parse("1970-01-01T00:00:00Z");
    private static final Instant FAR_FUTURE = Instant.parse("9999-01-01T00:00:00Z");

    private final EventRepository events;
    private final TicketTypeRepository ticketTypes;

    @Transactional(readOnly = true)
    public Page<EventResponse> search(String q, String city,
                                      Instant from, Instant to, Pageable pageable) {
        return events.searchPublic(
                Instant.now(),
                city == null ? "" : city.trim(),
                from == null ? FAR_PAST : from,
                to == null ? FAR_FUTURE : to,
                likePattern(q), pageable).map(EventResponse::from);
    }

    @Transactional(readOnly = true)
    public EventDetail detail(String slug) {
        Event e = events.findBySlug(slug)
                .filter(x -> x.getStatus() == EventStatus.PUBLISHED ||
                        x.getStatus() == EventStatus.ENDED) .orElseThrow(() ->
                        new ApiException(ErrorCode.NOT_FOUND, "Event not found"));
        Instant now = Instant.now();
        List<TicketTypePublic> types = ticketTypes
                .findByEventIdOrderByPricePesewasAsc(e.getId()).stream()
                .map(t -> new TicketTypePublic(t.getId(),
                        t.getName(), t.getPricePesewas(), t.available(),
                        !now.isBefore(t.getSalesStart()) && !now.isAfter(t.getSalesEnd())
                                && t.available() > 0, t.getSalesStart(), t.getSalesEnd())) .toList();
        return new EventDetail(EventResponse.from(e), types);
    }

    /* Turns "100%" into a safe LIKE pattern. '!' is the escape character used in the query. */
    private static String likePattern(String q) {
        if (q == null || q.isBlank()) { return "%"; }
        String t = q.trim();
        if (t.length() > 100) { t = t.substring(0, 100); }
        t = t.replace("!", "!!")
                .replace("%", "!%").replace("_", "!_");
        return "%" + t.toLowerCase(Locale.ROOT) + "%";
    }
}
