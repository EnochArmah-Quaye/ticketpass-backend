package com.ticketpass.ticketpass_api.repository;

import java.util.List; import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import com.ticketpass.ticketpass_api.entity.TicketType;

public interface TicketTypeRepository extends JpaRepository<TicketType, UUID>{

    long countByEventId(UUID eventId);

    List<TicketType> findByEventIdOrderByPricePesewasAsc(UUID eventId);
}
