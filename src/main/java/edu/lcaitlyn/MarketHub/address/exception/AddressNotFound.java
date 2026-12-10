package edu.lcaitlyn.MarketHub.address.exception;

public class AddressNotFound extends RuntimeException {
    public AddressNotFound(Long addressId) {
        super("Address '" + addressId + "' is not found");
    }
}
