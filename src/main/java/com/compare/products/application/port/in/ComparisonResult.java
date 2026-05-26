package com.compare.products.application.port.in;

import java.util.List;
import java.util.Map;

/**
 * The complete comparison response.
 * Contains metadata for the products (for headers) and the comparison matrix (for rows).
 */
public record ComparisonResult(
    List<ProductSummary> products,
    List<Map<String, Object>> comparison
) {}
