package com.ticketpass.ticketpass_api.controller;

import java.util.UUID;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import com.ticketpass.ticketpass_api.common.security.AuthenticatedUser;
import com.ticketpass.ticketpass_api.common.error.ApiException;
import com.ticketpass.ticketpass_api.common.error.ErrorCode;
import com.ticketpass.ticketpass_api.dto.CreateOrderRequest;
import com.ticketpass.ticketpass_api.service.OrderFacade;
import com.ticketpass.ticketpass_api.dto.OrderResponse;
import com.ticketpass.ticketpass_api.service.OrderService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class OrderController {

    private final OrderFacade facade;
    private final OrderService orderService;

    @PostMapping("/api/v1/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@AuthenticationPrincipal AuthenticatedUser u,
                                @RequestHeader("Idempotency-Key") String key,
                                @Valid @RequestBody CreateOrderRequest r) {
        if (key.length() < 8 || key.length() > 100 || !key.matches("[\\x21-\\x7E]+")) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED, "Idempotency-Key must be 8-100 printable characters");
        }
        return facade.create(u.id(), key, r);
    }

    @GetMapping("/api/v1/orders/{id}")
    public OrderResponse get(@AuthenticationPrincipal AuthenticatedUser u, @PathVariable UUID id) {
        return orderService.toResponse(id, u.id());
    }
}
