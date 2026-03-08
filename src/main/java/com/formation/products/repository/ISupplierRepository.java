package com.formation.products.repository;

import com.formation.products.model.Supplier;

import java.util.List;
import java.util.Optional;

public interface ISupplierRepository {
    Supplier save(Supplier supplier);
    Optional<Supplier> findById(Long id);
    List<Supplier> findAll();
    void delete(Long id);
}
