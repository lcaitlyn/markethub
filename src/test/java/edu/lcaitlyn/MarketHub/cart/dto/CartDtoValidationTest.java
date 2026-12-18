package edu.lcaitlyn.MarketHub.cart.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class CartDtoValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void createRequest_shouldAcceptValidData() {
        Set<ConstraintViolation<CreateCartItemRequest>> violations =
                validator.validate(new CreateCartItemRequest(1L, 3));

        assertThat(violations).isEmpty();
    }

    @Test
    void createRequest_shouldRejectNonPositiveQuantity() {
        assertThat(validator.validate(new CreateCartItemRequest(1L, 0))).isNotEmpty();
        assertThat(validator.validate(new CreateCartItemRequest(1L, -5))).isNotEmpty();
    }

    @Test
    void createRequest_shouldRejectNullQuantity() {
        assertThat(validator.validate(new CreateCartItemRequest(1L, null))).isNotEmpty();
    }

    @Test
    void createRequest_shouldRejectNullProductId() {
        assertThat(validator.validate(new CreateCartItemRequest(null, 1))).isNotEmpty();
    }

    @Test
    void updateDto_shouldAcceptValidQuantity() {
        assertThat(validator.validate(new UpdateCartItemRequest(5))).isEmpty();
    }

    @Test
    void updateDto_shouldRejectNonPositiveQuantity() {
        assertThat(validator.validate(new UpdateCartItemRequest(0))).isNotEmpty();
        assertThat(validator.validate(new UpdateCartItemRequest(-1))).isNotEmpty();
    }

    @Test
    void updateDto_shouldRejectNullQuantity() {
        assertThat(validator.validate(new UpdateCartItemRequest(null))).isNotEmpty();
    }
}
