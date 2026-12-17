package com.ticketpass.ticketpass_api.enums;

public enum EventStatus {

    DRAFT, PUBLISHED, CANCELLED, ENDED;

    public boolean canTransitionTo(EventStatus next) {
        return switch (this) {
            case DRAFT -> next == PUBLISHED || next == CANCELLED;
            case PUBLISHED -> next == CANCELLED || next == ENDED;
            case CANCELLED, ENDED -> false; // terminal
        };
    }

}
