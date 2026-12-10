package edu.lcaitlyn.MarketHub.seller.exceptions;

public class UserIsNotSellerException extends RuntimeException {
    public UserIsNotSellerException() {
        super("You are not a seller");
    }
}
