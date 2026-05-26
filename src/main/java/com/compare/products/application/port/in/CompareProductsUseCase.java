package com.compare.products.application.port.in;

import java.util.List;

/**
 * Input port (use-case boundary) for product comparison.
 *
 * This interface is the only entry point from the interface layer into
 * the application layer, ensuring the dependency rule of Clean Architecture.
 */
public interface CompareProductsUseCase {

    /**
     * Compare a set of products, optionally filtered to a subset of specification labels.
     *
     * @param ids    Required list of product IDs to compare. Must not be null or empty.
     * @param labels Optional list of specification labels to include.
     *               If null or empty, all comparable specifications are returned.
     * @return A ComparisonResult containing product metadata and the comparison matrix.
     */
    ComparisonResult compare(List<String> ids, List<String> labels);
}
