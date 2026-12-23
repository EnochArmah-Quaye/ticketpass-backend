package com.ticketpass.ticketpass_api.support;

import com.ticketpass.ticketpass_api.entity.Event;
import com.ticketpass.ticketpass_api.repository.EventRepository;
import com.ticketpass.ticketpass_api.enums.EventStatus;
import com.ticketpass.ticketpass_api.entity.TicketType;
import com.ticketpass.ticketpass_api.repository.TicketTypeRepository;
import com.ticketpass.ticketpass_api.enums.Role;
import com.ticketpass.ticketpass_api.entity.User;
import com.ticketpass.ticketpass_api.repository.UserRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;


/** Test data builder. Inserts rows straight through the repositories (no HTTP, no slow BCrypt). */
@Component
@RequiredArgsConstructor
public class TestFixtures {

    // cost 4 is fast; it is a valid BCrypt hash, which is all these users need
    private static final String HASH = new BCryptPasswordEncoder(4).encode("Str0ng!Passw0rd");

    private final UserRepository users;
    private final EventRepository events;
    private final TicketTypeRepository ticketTypes;

    public record Fixture(UUID organizerId, UUID eventId, UUID ticketTypeId, List<UUID> buyerIds) {}

    public Fixture eventWithTickets(int quantity, int buyers) {
        User organizer = newUser(Role.ORGANIZER);
        Event e = new Event();
        e.setOrganizerId(organizer.getId());
        e.setTitle("Fixture event");
        e.setVenue("Test Hall");
        e.setCity("Accra");
        e.setStartsAt(Instant.now().plus(Duration.ofDays(30)));
        e.setEndsAt(Instant.now().plus(Duration.ofDays(30)).plus(Duration.ofHours(4 )));
        e.setStatus(EventStatus.PUBLISHED);
        e.setSlug("fixture-" + UUID.randomUUID());
        e = events.saveAndFlush(e);
        TicketType type = ticketType(e.getId(), "Regular", 5000, quantity);
        List<UUID> buyerIds = new ArrayList<>();
        for (int i = 0; i < buyers; i++) {
            buyerIds.add(newUser(Role.BUYER).getId());
        }
        return new Fixture(organizer.getId(), e.getId(), type.getId(), buyerIds);
    }

    /** A ticket type whose sales window is open right now. */
    public TicketType ticketType(UUID eventId, String name, long pricePesewas, int quantity) {
        return ticketType(eventId, name, pricePesewas, quantity,
                Instant.now().minus(Duration.ofHours(1)), Instant.now().plus(Duration.ofDays(30)));
    }

    public TicketType ticketType(UUID eventId, String name, long pricePesewas, int quantity,
                                 Instant salesStart, Instant salesEnd) {
        TicketType t = new TicketType();
        t.setEventId(eventId);
        t.setName(name);
        t.setPricePesewas(pricePesewas);
        t.setQuantityTotal(quantity);
        t.setSalesStart(salesStart);
        t.setSalesEnd(salesEnd);
        return ticketTypes.saveAndFlush(t);
    }

    public User newUser(Role role) {
        User u = new User();
        u.setEmail(UUID.randomUUID() + "@fixture.dev");
        u.setPasswordHash(HASH);
        u.setFullName("Fixture " + role);
        u.setRole(role);
        return users.saveAndFlush(u);
    }
}
