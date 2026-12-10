package edu.lcaitlyn.MarketHub.checkout.utils;

import edu.lcaitlyn.MarketHub.address.utils.AddressMapper;
import edu.lcaitlyn.MarketHub.checkout.dto.CheckoutResponse;
import edu.lcaitlyn.MarketHub.checkout.entity.Checkout;
import edu.lcaitlyn.MarketHub.order.dto.OrderResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@AllArgsConstructor
public class CheckoutMapper {

    private final AddressMapper addressMapper;

    public CheckoutResponse toDto(Checkout checkout, List<OrderResponse> orders) {
        return new CheckoutResponse(
                checkout.getId(),
                checkout.getUser().getId(),
                orders,
                addressMapper.toDto(checkout.getAddress()),
                checkout.getStatus(),
                checkout.getTotalAmount(),
                checkout.getCreatedAt(),
                checkout.getUpdatedAt(),
                checkout.getExpiresAt()
        );
    }
}
