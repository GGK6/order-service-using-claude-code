package com.example.orderservice.exception;

import com.example.orderservice.entity.OrderStatus;

import java.util.UUID;

public class InvalidOrderStateException extends RuntimeException {

    public InvalidOrderStateException(UUID orderId, OrderStatus targetStatus, OrderStatus currentStatus) {
        super("Cannot transition order " + orderId + " to " + targetStatus + " from " + currentStatus);
    }
}
