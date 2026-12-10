package edu.lcaitlyn.MarketHub.address.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class AddressRequestValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void request_shouldAcceptValidData() {
        Set<ConstraintViolation<AddressRequest>> violations = validator.validate(
                new AddressRequest("Russia", "Moscow", "Tverskaya 1", "125009", true));

        assertThat(violations).isEmpty();
    }

    @Test
    void request_shouldAcceptNullIsDefault() {
        Set<ConstraintViolation<AddressRequest>> violations = validator.validate(
                new AddressRequest("Russia", "Moscow", "Tverskaya 1", "125009", null));

        assertThat(violations).isEmpty();
    }

    @Test
    void request_shouldRejectBlankFields() {
        assertThat(validator.validate(new AddressRequest("", "Moscow", "Tverskaya 1", "125009", false))).isNotEmpty();
        assertThat(validator.validate(new AddressRequest("Russia", "", "Tverskaya 1", "125009", false))).isNotEmpty();
        assertThat(validator.validate(new AddressRequest("Russia", "Moscow", " ", "125009", false))).isNotEmpty();
        assertThat(validator.validate(new AddressRequest("Russia", "Moscow", "Tverskaya 1", "", false))).isNotEmpty();
    }

    @Test
    void request_shouldRejectNullFields() {
        assertThat(validator.validate(new AddressRequest(null, "Moscow", "Tverskaya 1", "125009", false))).isNotEmpty();
        assertThat(validator.validate(new AddressRequest("Russia", null, "Tverskaya 1", "125009", false))).isNotEmpty();
        assertThat(validator.validate(new AddressRequest("Russia", "Moscow", null, "125009", false))).isNotEmpty();
        assertThat(validator.validate(new AddressRequest("Russia", "Moscow", "Tverskaya 1", null, false))).isNotEmpty();
    }
}
