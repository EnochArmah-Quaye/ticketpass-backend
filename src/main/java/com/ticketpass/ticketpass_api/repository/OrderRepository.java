package com.ticketpass.ticketpass_api.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.ticketpass.ticketpass_api.entity.Order;

public interface OrderRepository extends JpaRepository<Order, UUID> {

    Optional<Order> findByBuyerIdAndIdempotencyKey(UUID buyerId, String idempotencyKey);
    Optional<Order> findByIdAndBuyerId(UUID id, UUID buyerId);

    @Query(value = """
        SELECT * FROM orders
         WHERE status = 'PENDING' AND expires_at < now()
         ORDER BY expires_at
         LIMIT :batch
         FOR UPDATE SKIP LOCKED
        """, nativeQuery = true)
    List<Order> lockExpiredBatch(@Param("batch") int batch);
}
