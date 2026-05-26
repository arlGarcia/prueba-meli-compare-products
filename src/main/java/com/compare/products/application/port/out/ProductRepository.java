package com.compare.products.application.port.out;

import com.compare.products.domain.model.Product;

import java.util.List;
import java.util.Optional;

/**
 * Output port (repository abstraction) that the application layer drives.
 *
 * The infrastructure layer provides the concrete implementation;
 * the application layer only ever depends on this interface.
 */
public interface ProductRepository {

    /**
     * Find a single product by its unique identifier.
     *
     * @param id Product ID.
     * @return Optional containing the product, or empty if not found.
     */
    Optional<Product> findById(String id);

    /**
     * Retrieve every product in the data store.
     *
     * @return Unmodifiable list of all products.
     */
    List<Product> findAll();
}
