package edu.lcaitlyn.MarketHub.seller.exceptions;

public class UserIsAlreadyASellerException extends RuntimeException {

    public UserIsAlreadyASellerException() {
        super("You already have seller account!");
    }
}
