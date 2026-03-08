package com.formation.products.exception;

public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(Long id) {
        super("Commande non trouvée avec l'ID: " + id);
    }
}
