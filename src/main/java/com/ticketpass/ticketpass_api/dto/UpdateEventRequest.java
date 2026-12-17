package com.ticketpass.ticketpass_api.dto;

import java.time.Instant;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import com.fasterxml.jackson.annotation.JsonIgnore;

public record UpdateEventRequest(
                                 @NotBlank @Size(max = 200) String title,
                                 @Size(max = 5000) String description,
                                 @NotBlank @Size(max = 200) String venue,
                                 @NotBlank @Size(max = 100) String city,
                                 @NotNull @Future Instant startsAt,
                                 @NotNull Instant endsAt) {

    @AssertTrue(message = "endsAt must be after startsAt")
    @JsonIgnore
    public boolean isTimeRangeValid() {
        return startsAt == null || endsAt == null || endsAt.isAfter(startsAt);
    }
}
