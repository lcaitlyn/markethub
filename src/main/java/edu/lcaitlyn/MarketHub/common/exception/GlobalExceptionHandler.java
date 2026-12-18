package edu.lcaitlyn.MarketHub.common.exception;

import edu.lcaitlyn.MarketHub.address.exception.AddressNotFound;
import edu.lcaitlyn.MarketHub.cart.exception.CartItemNotFoundException;
import edu.lcaitlyn.MarketHub.cart.exception.CartLimitExceededException;
import edu.lcaitlyn.MarketHub.cart.exception.CartNotFoundException;
import edu.lcaitlyn.MarketHub.category.exception.CategoryNotFound;
import edu.lcaitlyn.MarketHub.checkout.exception.CheckoutExpiredException;
import edu.lcaitlyn.MarketHub.checkout.exception.CheckoutNotCancellableException;
import edu.lcaitlyn.MarketHub.checkout.exception.CheckoutNotFound;
import edu.lcaitlyn.MarketHub.checkout.exception.EmptyCartException;
import edu.lcaitlyn.MarketHub.checkout.exception.IdempotencyKeyConflictException;
import edu.lcaitlyn.MarketHub.checkout.exception.OutOfStockException;
import edu.lcaitlyn.MarketHub.order.exception.InvalidOrderStatusTransitionException;
import edu.lcaitlyn.MarketHub.order.exception.OrderNotFound;
import edu.lcaitlyn.MarketHub.product.exception.InsufficientStockException;
import edu.lcaitlyn.MarketHub.product.exception.ProductNotFoundException;
import edu.lcaitlyn.MarketHub.seller.exceptions.UserIsAlreadyASellerException;
import edu.lcaitlyn.MarketHub.seller.exceptions.UserIsNotSellerException;
import edu.lcaitlyn.MarketHub.user.exceptions.UserNotFoundException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserIsNotSellerException.class)
    public ResponseEntity<?> handleUserIsNotSellerException(UserIsNotSellerException e) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(e.getMessage());
    }

    @ExceptionHandler(UserIsAlreadyASellerException.class)
    public ResponseEntity<?> handleUserIsAlreadyASellerException(UserIsAlreadyASellerException e) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(e.getMessage());
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<?> handleUserNotFoundException(UserNotFoundException e) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(e.getMessage());
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<?> handleProductNotFoundException(ProductNotFoundException e) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(e.getMessage());
    }

    @ExceptionHandler(CategoryNotFound.class)
    public ResponseEntity<?> handleCategoryNotFound(CategoryNotFound e) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(e.getMessage());
    }

    @ExceptionHandler(CartNotFoundException.class)
    public ResponseEntity<?> handleCartNotFoundException(CartNotFoundException e) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(e.getMessage());
    }

    @ExceptionHandler(CartItemNotFoundException.class)
    public ResponseEntity<?> handleCartItemNotFoundException(CartItemNotFoundException e) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(e.getMessage());
    }

    @ExceptionHandler(AddressNotFound.class)
    public ResponseEntity<?> handleAddressNotFound(AddressNotFound e) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(e.getMessage());
    }

    @ExceptionHandler(OrderNotFound.class)
    public ResponseEntity<?> handleOrderNotFound(OrderNotFound e) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(e.getMessage());
    }

    @ExceptionHandler(EmptyCartException.class)
    public ResponseEntity<?> handleEmptyCartException(EmptyCartException e) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(e.getMessage());
    }

    @ExceptionHandler(OutOfStockException.class)
    public ResponseEntity<?> handleOutOfStockException(OutOfStockException e) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(e.getMessage());
    }

    @ExceptionHandler(CheckoutNotFound.class)
    public ResponseEntity<?> handleCheckoutNotFound(CheckoutNotFound e) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(e.getMessage());
    }

    @ExceptionHandler(CheckoutExpiredException.class)
    public ResponseEntity<?> handleCheckoutExpiredException(CheckoutExpiredException e) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(e.getMessage());
    }

    @ExceptionHandler(IdempotencyKeyConflictException.class)
    public ResponseEntity<?> handleIdempotencyKeyConflictException(IdempotencyKeyConflictException e) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(e.getMessage());
    }

    @ExceptionHandler(CheckoutNotCancellableException.class)
    public ResponseEntity<?> handleCheckoutNotCancellableException(CheckoutNotCancellableException e) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(e.getMessage());
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<?> handleInsufficientStockException(InsufficientStockException e) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> handleDataIntegrityViolationException(DataIntegrityViolationException e) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body("Duplicate request, please retry");
    }

    @ExceptionHandler(InvalidOrderStatusTransitionException.class)
    public ResponseEntity<?> handleInvalidOrderStatusTransitionException(InvalidOrderStatusTransitionException e) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(e.getMessage());
    }

    @ExceptionHandler(CartLimitExceededException.class)
    public ResponseEntity<?> handleCartLimitExceededException(CartLimitExceededException e) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(e.getMessage());
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<?> handleConstraintViolationException(ConstraintViolationException e) {
        String message = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining("; "));
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(message);
    }
}
