package edu.lcaitlyn.MarketHub.checkout.scheduler;

import edu.lcaitlyn.MarketHub.checkout.service.CheckoutExpirationService;
import lombok.AllArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class CheckoutExpirationScheduler {

    private final CheckoutExpirationService expirationService;

    @Scheduled(fixedDelay = 60_000)
    public void expireOverdueCheckouts() {
        expirationService.expireOverdueCheckouts();
    }

}
