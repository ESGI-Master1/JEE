package com.formation.products.exception;

public class DuplicateProductException extends RuntimeException {

    public DuplicateProductException(String sku) {
        super("Un produit avec le SKU '" + sku + "' existe déjà");
    }
}
