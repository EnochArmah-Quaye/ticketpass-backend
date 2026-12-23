package com.ticketpass.ticketpass_api.controller;

import com.ticketpass.ticketpass_api.AbstractIntegrationTest;
import com.ticketpass.ticketpass_api.common.error.ApiException;
import com.ticketpass.ticketpass_api.common.error.ErrorCode;
import com.ticketpass.ticketpass_api.support.TestFixtures;
import com.ticketpass.ticketpass_api.dto.CreateOrderRequest;
import com.ticketpass.ticketpass_api.service.OrderExpiryService;
import com.ticketpass.ticketpass_api.service.OrderFacade;
import com.ticketpass.ticketpass_api.dto.OrderItemRequest;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class OrderFlowIT extends AbstractIntegrationTest {

    @Autowired OrderFacade orders;
    @Autowired OrderExpiryService expiry;
    @Autowired JdbcTemplate jdbc;
    @Autowired TestFixtures fixtures;

    private static CreateOrderRequest request(UUID... typeIds) {
        return new CreateOrderRequest(java.util.Arrays.stream(typeIds)
                .map(id -> new OrderItemRequest(id, 1)).toList());
    }

    private int sold(UUID typeId) {
        return jdbc.queryForObject("SELECT quantity_sold FROM ticket_types WHERE id = ?", Integer.class, typeId);
    }

    @Test
    void idempotentReplayReturnsSameOrderAndReservesOnce() {
        var fx = fixtures.eventWithTickets(10, 1);
        UUID buyer = fx.buyerIds().get(0);
        var first = orders.create(buyer, "same-key-12345", request(fx.ticketTypeId()));
        var second = orders.create(buyer, "same-key-12345", request(fx.ticketTypeId()));
        assertThat(second.id()).isEqualTo(first.id());
        assertThat(sold(fx.ticketTypeId())).isEqualTo(1);
    }

    @Test
    void orderIsAllOrNothing() {
        var fx = fixtures.eventWithTickets(1, 1);
        UUID soldOutType = fixtures.ticketType(fx.eventId(), "Sold out", 5000, 0).getId();
        assertThatThrownBy(() -> orders.create(fx.buyerIds().get(0), "rollback-key-1",
                request(fx.ticketTypeId(), soldOutType)))
                .isInstanceOfSatisfying(ApiException.class, e -> assertThat(e.code()).isEqualTo(ErrorCode.SOLD_OUT));
        assertThat(sold(fx.ticketTypeId())).isZero();       // the first reservation was rolled back
    }

    @Test
    void closedSalesWindowReturnsSalesClosed() {
        var fx = fixtures.eventWithTickets(5, 1);
        UUID later = fixtures.ticketType(fx.eventId(), "Later", 5000, 5,
                Instant.now().plus(Duration.ofDays(1)), Instant.now().plus(Duration.ofDays(2))).getId();
        assertThatThrownBy(() -> orders.create(fx.buyerIds().get(0), "window-key-123", request(later)))
                .isInstanceOfSatisfying(ApiException.class, e -> assertThat(e.code()).isEqualTo(ErrorCode.SALES_CLOSED));
    }

    @Test
    void expiredOrderReleasesItsStockOnlyOnce() {
        var fx = fixtures.eventWithTickets(5, 1);
        var order = orders.create(fx.buyerIds().get(0), "expiry-key-123", request(fx.ticketTypeId()));
        assertThat(sold(fx.ticketTypeId())).isEqualTo(1);

        jdbc.update("UPDATE orders SET expires_at = now() - interval '1 minute' WHERE id = ?", order.id());
        assertThat(expiry.expireBatch(100)).isGreaterThanOrEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT status FROM orders WHERE id = ?", String.class, order.id()))
                .isEqualTo("EXPIRED");
        assertThat(sold(fx.ticketTypeId())).isZero();

        expiry.expireBatch(100);                              // running again must not release twice
        assertThat(sold(fx.ticketTypeId())).isZero();
    }
}
