package com.ticketpass.ticketpass_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import com.ticketpass.ticketpass_api.enums.Role;

public record RegisterRequest(
                              @NotBlank @Email @Size(max = 255) String email,
                              @NotBlank @Size(min = 10, max = 72) String password,
                              @NotBlank @Size(max = 120) String fullName,
                              @NotNull Role role ) {}
