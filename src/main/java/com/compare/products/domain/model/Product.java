package com.compare.products.domain.model;

import java.util.List;

/**
 * Core domain entity representing any comparable product.
 *
 * Design decision: instead of a class hierarchy (Product → Smartphone, Product → Laptop ...),
 * we use a flat {@code specifications} list so the domain stays open for any product category
 * without requiring code changes.
 *
 * @param id             Unique identifier (e.g. "p1").
 * @param name           Display name.
 * @param description    Short marketing description.
 * @param price          Base price in USD.
 * @param imageUrl       URL of the product image.
 * @param rating         Average user rating (0.0 – 5.0).
 * @param category       Free-text category label (e.g. "Smartphone", "Laptop").
 * @param specifications List of typed attributes; some may be excluded from comparison.
 */
public record Product(
        String id,
        String name,
        String description,
        double price,
        String imageUrl,
        double rating,
        String category,
        List<Specification> specifications
) {}
