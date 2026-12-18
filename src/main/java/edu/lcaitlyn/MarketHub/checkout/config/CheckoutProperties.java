package edu.lcaitlyn.MarketHub.checkout.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "checkout")
@Getter
@Setter
public class CheckoutProperties {

    private long expirationMinutes = 15;
}
