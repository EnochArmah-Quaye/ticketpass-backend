package com.ticketpass.ticketpass_api.controller;

import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ticketpass.ticketpass_api.common.security.AuthenticatedUser;

@RestController
public class MeController {

    @GetMapping("/api/v1/me")
    public Map<String, Object> me(@AuthenticationPrincipal AuthenticatedUser u) {
        return Map.of("id", u.id(), "role", u.role());
    }
}
