package com.ticketpass.ticketpass_api.service;

import com.ticketpass.ticketpass_api.AbstractIntegrationTest;
import com.ticketpass.ticketpass_api.common.error.ApiException;
import com.ticketpass.ticketpass_api.common.error.ErrorCode;
import com.ticketpass.ticketpass_api.support.TestFixtures;
import com.ticketpass.ticketpass_api.dto.CreateOrderRequest;
import com.ticketpass.ticketpass_api.dto.OrderItemRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Invariant: with 100 tickets and 500 simultaneous buyers, exactly 100 orders succeed,
 * 400 get SOLD_OUT, and quantity_sold ends at exactly 100. Never an oversell.
 */
public class OversellIT extends AbstractIntegrationTest {

    @Autowired OrderFacade orders;
    @Autowired JdbcTemplate jdbc;
    @Autowired TestFixtures fixtures;

    @Test
    void fiveHundredBuyersFightOverOneHundredTickets() throws Exception {
        var fx = fixtures.eventWithTickets(100, 500);
        int threads = 500;
        var pool = Executors.newFixedThreadPool(threads);
        var ready = new CountDownLatch(threads);
        var go = new CountDownLatch(1);
        var ok = new AtomicInteger();
        var soldOut = new AtomicInteger();
        var other = new ConcurrentLinkedQueue<Throwable>();

        List<Future<?>> futures = new ArrayList<>();
        for (UUID buyer : fx.buyerIds()) {
            futures.add(pool.submit(() -> {
                ready.countDown();
                try { go.await(); } catch (InterruptedException e) { return; }
                try {
                    orders.create(buyer, UUID.randomUUID().toString(),
                            new CreateOrderRequest(List.of(new OrderItemRequest(fx.ticketTypeId(), 1))));
                    ok.incrementAndGet();
                } catch (ApiException e) {
                    if (e.code() == ErrorCode.SOLD_OUT) soldOut.incrementAndGet(); else other.add(e);
                } catch (Throwable t) {
                    other.add(t);
                }
            }));
        }
        ready.await();
        go.countDown();                                        // release all threads together
        for (var f : futures) f.get(60, TimeUnit.SECONDS);
        pool.shutdown();

        assertThat(other).isEmpty();
        assertThat(ok.get()).isEqualTo(100);
        assertThat(soldOut.get()).isEqualTo(400);
        assertThat(jdbc.queryForObject("SELECT quantity_sold FROM ticket_types WHERE id = ?",
                Integer.class, fx.ticketTypeId())).isEqualTo(100);
        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM orders o JOIN order_items i ON i.order_id = o.id WHERE i.ticket_type_id = ?",
                Integer.class, fx.ticketTypeId())).isEqualTo(100);
    }
}
