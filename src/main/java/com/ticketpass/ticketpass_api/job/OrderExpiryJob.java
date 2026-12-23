package com.ticketpass.ticketpass_api.job;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.ticketpass.ticketpass_api.service.OrderExpiryService;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderExpiryJob {
    private final OrderExpiryService service;

    @Scheduled(fixedDelayString = "PT1M", initialDelayString = "PT30S")
    public void run() {
        int total = 0, n;
        do { n = service.expireBatch(100); total += n; } while (n == 100);
// drain backlog
        if (total > 0) log.info("Expired {} pending orders", total);
    }
}
