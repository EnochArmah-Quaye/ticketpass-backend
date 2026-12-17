package com.ticketpass.ticketpass_api.controller;

import java.util.UUID;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import com.ticketpass.ticketpass_api.common.security.AuthenticatedUser;
import com.ticketpass.ticketpass_api.dto.CreateEventRequest;
import com.ticketpass.ticketpass_api.dto.EventResponse;
import com.ticketpass.ticketpass_api.service.EventService;
import com.ticketpass.ticketpass_api.dto.UpdateEventRequest;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class OrganizerEventController {

    private final EventService service;

    @PostMapping("/api/v1/events")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ORGANIZER')")
    public EventResponse create(@AuthenticationPrincipal AuthenticatedUser u,
                                @Valid @RequestBody CreateEventRequest r) {
        return service.create(u.id(), r);
    }

    @PutMapping("/api/v1/events/{id}")
    @PreAuthorize("hasRole('ORGANIZER')")
    public EventResponse update(@AuthenticationPrincipal AuthenticatedUser u,
                                @PathVariable UUID id, @Valid @RequestBody UpdateEventRequest r) {
        return service.update(u.id(), id, r);
    }

    @GetMapping("/api/v1/organizer/events")
    @PreAuthorize("hasRole('ORGANIZER')")
    public Page<EventResponse> mine(@AuthenticationPrincipal AuthenticatedUser u,
                                    @PageableDefault(size = 20) Pageable p) {
        return service.listMine(u.id(), p);
    }

    @PostMapping("/api/v1/events/{id}/publish")
    @PreAuthorize("hasRole('ORGANIZER')")
    public EventResponse publish(@AuthenticationPrincipal AuthenticatedUser u,
                                 @PathVariable UUID id) {
        return service.publish(u.id(), id);
    }
}
