package com.ticketpass.ticketpass_api.dto;

public record AuthResponse(String accessToken,
                           String refreshToken,
                           String tokenType,
                           long expiresIn) {}
