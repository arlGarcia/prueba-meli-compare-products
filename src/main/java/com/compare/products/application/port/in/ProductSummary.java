package com.compare.products.application.port.in;

/**
 * A summary of a product for use in comparison headers.
 */
public record ProductSummary(
    String id,
    String name,
    double price,
    String imageUrl,
    double rating,
    String category
) {}
