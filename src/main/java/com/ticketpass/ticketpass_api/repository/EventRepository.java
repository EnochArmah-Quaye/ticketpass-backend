package com.ticketpass.ticketpass_api.repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.ticketpass.ticketpass_api.entity.Event;

public interface EventRepository extends JpaRepository<Event, UUID> {

    Optional<Event> findBySlug(String slug);

    Optional<Event> findByIdAndOrganizerId(UUID id, UUID organizerId);

    Page<Event> findByOrganizerIdOrderByStartsAtDesc(UUID organizerId, Pageable pageable);

    // Public search. We never pass null: "" means "no city filter", and the date/pattern
    // values are filled in by PublicEventService. That avoids Postgres "unknown type" errors.
    @Query("""
           select e from Event e
           where e.status = com.ticketpass.ticketpass_api.enums.EventStatus.PUBLISHED
           and e.endsAt > :now
           and (:city = '' or lower(e.city) = lower(:city))
           and e.startsAt >= :fromDate
           and e.startsAt < :toDate
           and lower(e.title) like :pattern escape '!'
           """)
    Page<Event> searchPublic(@Param("now") Instant now, @Param("city") String city,
                             @Param("fromDate") Instant fromDate, @Param("toDate") Instant toDate,
                             @Param("pattern") String pattern, Pageable pageable);
}
