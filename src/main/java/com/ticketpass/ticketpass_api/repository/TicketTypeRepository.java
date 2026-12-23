package com.ticketpass.ticketpass_api.repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.ticketpass.ticketpass_api.entity.TicketType;

public interface TicketTypeRepository extends JpaRepository<TicketType, UUID>{

    long countByEventId(UUID eventId);

    List<TicketType> findByEventIdOrderByPricePesewasAsc(UUID eventId);

    List<TicketType> findByIdIn(Collection<UUID> ids);

    // The whole "check and take the stock" decision happens in ONE SQL statement.
    // Returns 1 if the stock was reserved, 0 if it was not.
    @Modifying(flushAutomatically = true)
    @Query(value = """
                    UPDATE ticket_types
                    SET quantity_sold = quantity_sold + :qty
                    WHERE id = :id
                    AND quantity_sold + :qty <= quantity_total
                     AND sales_start <= now() AND sales_end >= now()
                    """, nativeQuery = true)
    int reserve(@Param("id") UUID id, @Param("qty") int qty);

    @Modifying(flushAutomatically = true)
    @Query(value = """ 
            UPDATE ticket_types
            SET quantity_sold = quantity_sold - :qty
            WHERE id = :id AND quantity_sold - :qty >= 0
            """, nativeQuery = true)
    int release(@Param("id") UUID id, @Param("qty") int qty);
}
