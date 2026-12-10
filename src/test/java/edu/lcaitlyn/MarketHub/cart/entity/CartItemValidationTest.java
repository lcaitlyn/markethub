package edu.lcaitlyn.MarketHub.cart.entity;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CartItemValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void shouldAcceptPositiveQuantity() {
        CartItem cartItem = new CartItem();
        cartItem.setQuantity(2);

        assertThat(validator.validate(cartItem)).isEmpty();
    }

    @Test
    void shouldRejectNonPositiveQuantity() {
        CartItem zero = new CartItem();
        zero.setQuantity(0);
        CartItem negative = new CartItem();
        negative.setQuantity(-3);

        assertThat(validator.validate(zero)).isNotEmpty();
        assertThat(validator.validate(negative)).isNotEmpty();
    }
}
