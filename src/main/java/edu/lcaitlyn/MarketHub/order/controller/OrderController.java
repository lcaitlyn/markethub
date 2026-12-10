package edu.lcaitlyn.MarketHub.order.controller;

import edu.lcaitlyn.MarketHub.common.auth.CustomUserDetails;
import edu.lcaitlyn.MarketHub.enums.OrderStatus;
import edu.lcaitlyn.MarketHub.order.dto.OrderResponse;
import edu.lcaitlyn.MarketHub.order.service.OrderService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
@RequestMapping("/api/sellers/orders")
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    public Page<OrderResponse> getOrders(
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return orderService.getOrders(pageable, userDetails);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<?> getOrder(
            @PathVariable Long orderId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        OrderResponse order = orderService.getOrder(orderId, userDetails);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(order);
    }

    @PatchMapping("/{orderId}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long orderId,
            @RequestBody OrderStatus orderStatus,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        OrderResponse order = orderService.updateOrder(orderId, orderStatus, userDetails);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(order);
    }
}
