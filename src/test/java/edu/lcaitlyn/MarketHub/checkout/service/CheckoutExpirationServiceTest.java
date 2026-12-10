package edu.lcaitlyn.MarketHub.checkout.service;

import edu.lcaitlyn.MarketHub.checkout.entity.Checkout;
import edu.lcaitlyn.MarketHub.checkout.repository.CheckoutRepository;
import edu.lcaitlyn.MarketHub.enums.CheckoutStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CheckoutExpirationServiceTest {

    @Mock
    private CheckoutRepository checkoutRepository;

    @Mock
    private CheckoutCompensationService compensationService;

    private CheckoutExpirationService expirationService;

    @BeforeEach
    void setUp() {
        expirationService = new CheckoutExpirationService(checkoutRepository, compensationService);
    }

    @Test
    void expiresCheckoutAndCompensates() {
        Checkout checkout = checkout(1L);

        when(checkoutRepository.findAllByStatusAndExpiresAtBefore(eq(CheckoutStatus.PENDING_PAYMENT), any(LocalDateTime.class)))
                .thenReturn(List.of(checkout));
        when(checkoutRepository.tryUpdateStatus(eq(1L), eq(CheckoutStatus.PENDING_PAYMENT), eq(CheckoutStatus.EXPIRED), any(LocalDateTime.class)))
                .thenReturn(1);

        expirationService.expireOverdueCheckouts();

        verify(compensationService).cancelOrdersAndReleaseStock(checkout);
    }

    @Test
    void doesNothingWhenNoExpiredCheckouts() {
        when(checkoutRepository.findAllByStatusAndExpiresAtBefore(eq(CheckoutStatus.PENDING_PAYMENT), any(LocalDateTime.class)))
                .thenReturn(List.of());

        expirationService.expireOverdueCheckouts();

        verifyNoInteractions(compensationService);
    }

    @Test
    void skipsCheckoutWhenStatusUpdateLostRace() {
        Checkout checkout = checkout(1L);

        when(checkoutRepository.findAllByStatusAndExpiresAtBefore(eq(CheckoutStatus.PENDING_PAYMENT), any(LocalDateTime.class)))
                .thenReturn(List.of(checkout));
        when(checkoutRepository.tryUpdateStatus(eq(1L), eq(CheckoutStatus.PENDING_PAYMENT), eq(CheckoutStatus.EXPIRED), any(LocalDateTime.class)))
                .thenReturn(0);

        expirationService.expireOverdueCheckouts();

        verifyNoInteractions(compensationService);
    }

    @Test
    void processesEveryExpiredCheckout() {
        Checkout firstCheckout = checkout(1L);
        Checkout secondCheckout = checkout(2L);

        when(checkoutRepository.findAllByStatusAndExpiresAtBefore(eq(CheckoutStatus.PENDING_PAYMENT), any(LocalDateTime.class)))
                .thenReturn(List.of(firstCheckout, secondCheckout));
        when(checkoutRepository.tryUpdateStatus(any(), eq(CheckoutStatus.PENDING_PAYMENT), eq(CheckoutStatus.EXPIRED), any(LocalDateTime.class)))
                .thenReturn(1);

        expirationService.expireOverdueCheckouts();

        verify(compensationService).cancelOrdersAndReleaseStock(firstCheckout);
        verify(compensationService).cancelOrdersAndReleaseStock(secondCheckout);
    }

    private Checkout checkout(Long id) {
        Checkout checkout = new Checkout();
        checkout.setId(id);
        checkout.setStatus(CheckoutStatus.PENDING_PAYMENT);
        checkout.setExpiresAt(LocalDateTime.now().minusMinutes(1));
        return checkout;
    }
}
