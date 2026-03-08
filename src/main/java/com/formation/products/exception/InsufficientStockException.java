package com.formation.products.exception;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(String productName, int requested, int available) {
        super("Stock insuffisant pour '" + productName + "' (demandé: " + requested + ", disponible: " + available + ")");
    }
}
