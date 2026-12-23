package com.ticketpass.ticketpass_api.service;

import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import com.ticketpass.ticketpass_api.dto.CreateOrderRequest;
import com.ticketpass.ticketpass_api.entity.Order;
import com.ticketpass.ticketpass_api.repository.OrderRepository;
import com.ticketpass.ticketpass_api.dto.OrderResponse;

@Service
@RequiredArgsConstructor
public class OrderFacade { // NOT @Transactional on purpose

    private final OrderService tx;
    private final OrderRepository orders;

    public OrderResponse create(UUID buyerId, String key, CreateOrderRequest req) {
        var existing = orders.findByBuyerIdAndIdempotencyKey(buyerId, key);
        if (existing.isPresent()) {
            return tx.toResponse(existing.get().getId(), buyerId);
        }
        try {
            return tx.createInNewTransaction(buyerId, key, req); // runs in its own transaction
        } catch (DataIntegrityViolationException e) {
            // A parallel request with the same key won the insert: return ITS order
            Order won = orders.findByBuyerIdAndIdempotencyKey(buyerId, key).orElseThrow(() -> e);
            return tx.toResponse(won.getId(), buyerId);
        }
    }
}
