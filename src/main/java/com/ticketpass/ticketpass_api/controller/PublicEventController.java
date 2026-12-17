package com.ticketpass.ticketpass_api.controller;

import java.time.Instant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import com.ticketpass.ticketpass_api.dto.EventDetail;
import com.ticketpass.ticketpass_api.dto.EventResponse;
import com.ticketpass.ticketpass_api.service.PublicEventService;

@RestController
@RequiredArgsConstructor
public class PublicEventController {

    private final PublicEventService service;

    @GetMapping("/api/v1/events")
    public Page<EventResponse> list(@RequestParam(required = false) String q,
                                    @RequestParam(required = false) String city,
                                    @RequestParam(required = false) Instant from,
                                    @RequestParam(required = false) Instant to,
                                    @PageableDefault(size = 20, sort = "startsAt") Pageable pageable) {
        return service.search(q, city, from, to, pageable);
    }

    @GetMapping("/api/v1/events/{slug}")
    public EventDetail detail(@PathVariable String slug) {
        return service.detail(slug);
    }
}
