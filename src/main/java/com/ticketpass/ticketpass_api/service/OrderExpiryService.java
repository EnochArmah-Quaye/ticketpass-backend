package com.ticketpass.ticketpass_api.service;

import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ticketpass.ticketpass_api.repository.TicketTypeRepository;
import com.ticketpass.ticketpass_api.entity.Order;
import com.ticketpass.ticketpass_api.entity.OrderItem;
import com.ticketpass.ticketpass_api.repository.OrderRepository;
import com.ticketpass.ticketpass_api.enums.OrderStatus;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderExpiryService {
    private final OrderRepository orders;
    private final TicketTypeRepository ticketTypes;

    @Transactional                                         // one transaction per batch
    public int expireBatch(int size) {
        List<Order> batch = orders.lockExpiredBatch(size);
        for (Order o : batch) {
            o.setStatus(OrderStatus.EXPIRED);
            o.getItems().stream()
                    .sorted(Comparator.comparing(OrderItem::getTicketTypeId))
// same lock order as reservation
                    .forEach(i -> ticketTypes.release(i.getTicketTypeId(), i.getQuantity()));
        }
        return batch.size();
    }
}
