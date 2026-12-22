package com.ticketpass.ticketpass_api.service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ticketpass.ticketpass_api.common.config.AppProperties;
import com.ticketpass.ticketpass_api.common.error.ApiException;
import com.ticketpass.ticketpass_api.common.error.ErrorCode;
import com.ticketpass.ticketpass_api.entity.Event;
import com.ticketpass.ticketpass_api.repository.EventRepository;
import com.ticketpass.ticketpass_api.enums.EventStatus;
import com.ticketpass.ticketpass_api.entity.TicketType;
import com.ticketpass.ticketpass_api.repository.TicketTypeRepository;
import com.ticketpass.ticketpass_api.dto.CreateOrderRequest;
import com.ticketpass.ticketpass_api.entity.Order;
import com.ticketpass.ticketpass_api.entity.OrderItem;
import com.ticketpass.ticketpass_api.dto.OrderLine;
import com.ticketpass.ticketpass_api.repository.OrderRepository;
import com.ticketpass.ticketpass_api.dto.OrderResponse;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final AppProperties props;
    private final OrderRepository orders;
    private final TicketTypeRepository ticketTypes;
    private final EventRepository events;
    private final Clock clock;

    @Transactional
    public OrderResponse createInNewTransaction(UUID buyerId, String key, CreateOrderRequest req) {
        // 1. Merge duplicate lines, then SORT by ticketTypeId (deadlock prevention, see below)
        Map<UUID, Integer> wanted = new TreeMap<>();
        req.items().forEach(i -> wanted.merge(i.ticketTypeId(), i.quantity(), Integer::sum));
        int totalTickets = wanted.values().stream().mapToInt(Integer::intValue).sum();
        if (totalTickets > props.order().maxTicketsPerOrder()) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED, "Too many tickets in one order");
        }

        // 2. Load ticket types + event, validate
        Map<UUID, TicketType> types = ticketTypes.findByIdIn(wanted.keySet()).stream()
                .collect(Collectors.toMap(TicketType::getId, t -> t));
        if (types.size() != wanted.size()) {
            throw new ApiException(ErrorCode.NOT_FOUND, "Ticket type not found");
        }
        Set<UUID> eventIds = types.values().stream().map(TicketType::getEventId).collect(Collectors.toSet());
        if (eventIds.size() != 1) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED, "All tickets must be for one event");
        }
        Event event = events.findById(eventIds.iterator().next()).orElseThrow();
        if (event.getStatus() != EventStatus.PUBLISHED || !event.getEndsAt().isAfter(Instant.now(clock))) {
            throw new ApiException(ErrorCode.NOT_FOUND, "Event not available");
        }

        // 3. Reserve stock, in sorted order, atomically per ticket type
        long total = 0;
        Order order = new Order();
        for (var entry : wanted.entrySet()) {            // TreeMap iterates in key order
            TicketType t = types.get(entry.getKey());
            int rows = ticketTypes.reserve(t.getId(), entry.getValue());
            if (rows == 0) {
                throw soldOutOrClosed(t.getId());
            }
            long line = Math.multiplyExact(t.getPricePesewas(), (long) entry.getValue());
            total = Math.addExact(total, line);
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setTicketTypeId(t.getId());
            item.setQuantity(entry.getValue());
            item.setUnitPricePesewas(t.getPricePesewas());
            order.getItems().add(item);
        }
        order.setBuyerId(buyerId);
        order.setEventId(event.getId());
        order.setTotalPesewas(total);                     // computed server-side, never from the client
        order.setIdempotencyKey(key);
        order.setPaystackReference("tp_" + UUID.randomUUID().toString().replace("-", ""));
        order.setExpiresAt(Instant.now(clock).plus(props.order().holdDuration()));
        orders.saveAndFlush(order);
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse toResponse(UUID orderId, UUID buyerId) {
        Order o = orders.findByIdAndBuyerId(orderId, buyerId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Order not found"));
        return toResponse(o);
    }

    OrderResponse toResponse(Order o) {
        List<OrderLine> lines = o.getItems().stream()
                .map(i -> new OrderLine(i.getTicketTypeId(), i.getQuantity(), i.getUnitPricePesewas(),
                        i.getQuantity() * i.getUnitPricePesewas()))
                .toList();
        // Tickets are added on Day 8, once payment can issue them.
        return new OrderResponse(o.getId(), o.getStatus(), o.getTotalPesewas(), "GHS", o.getExpiresAt(),
                o.getPaymentUrl(), lines, List.of());
    }

    private ApiException soldOutOrClosed(UUID ticketTypeId) {
        TicketType t = ticketTypes.findById(ticketTypeId).orElseThrow();
        Instant now = Instant.now(clock);
        boolean open = !now.isBefore(t.getSalesStart()) && !now.isAfter(t.getSalesEnd());
        return open ? new ApiException(ErrorCode.SOLD_OUT, "Sold out")
                : new ApiException(ErrorCode.SALES_CLOSED, "Ticket sales are closed");
    }

}
