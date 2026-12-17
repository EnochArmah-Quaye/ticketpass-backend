package com.ticketpass.ticketpass_api.controller;

import java.util.UUID;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import com.ticketpass.ticketpass_api.common.security.AuthenticatedUser;
import com.ticketpass.ticketpass_api.dto.CreateTicketTypeRequest;
import com.ticketpass.ticketpass_api.dto.TicketTypeResponse;
import com.ticketpass.ticketpass_api.service.TicketTypeService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class TicketTypeController {

    private final TicketTypeService service;

    @PostMapping("/api/v1/events/{id}/ticket-types")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ORGANIZER')")
    public TicketTypeResponse add(@AuthenticationPrincipal AuthenticatedUser u,
                                  @PathVariable UUID id,
                                  @Valid @RequestBody CreateTicketTypeRequest r) {
        return service.add(u.id(), id, r);
    }
}
