package com.compare.products.application.service;

import com.compare.products.application.exception.InvalidRequestException;
import com.compare.products.application.exception.ProductNotFoundException;
import com.compare.products.application.port.in.ComparisonResult;
import com.compare.products.application.port.in.ProductSummary;
import com.compare.products.application.port.in.CompareProductsUseCase;
import com.compare.products.application.port.out.ProductRepository;
import com.compare.products.domain.model.Product;
import com.compare.products.domain.model.Specification;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Core comparison algorithm — the "heart" of the application.
 */
@Service
public class CompareProductsService implements CompareProductsUseCase {

    private final ProductRepository productRepository;

    public CompareProductsService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public ComparisonResult compare(List<String> ids, List<String> labels) {

        // --- Step 1: validate input ---
        if (ids == null || ids.isEmpty()) {
            throw new InvalidRequestException("At least one product ID must be provided via the 'ids' parameter.");
        }

        // --- Step 2: resolve products ---
        List<Product> products = ids.stream()
                .map(id -> productRepository.findById(id.trim())
                        .orElseThrow(() -> new ProductNotFoundException(
                                "Product not found with id: '" + id + "'")))
                .collect(Collectors.toList());

        // --- Step 3: collect all unique comparable labels (order-preserving) ---
        Set<String> allComparableLabels = products.stream()
                .flatMap(p -> p.specifications().stream())
                .filter(Specification::isComparable)
                .map(Specification::label)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        // --- Step 4: apply optional label filter ---
        Set<String> activeLabels;
        if (labels != null && !labels.isEmpty()) {
            activeLabels = allComparableLabels.stream()
                    .filter(l -> labels.stream()
                            .anyMatch(requested -> requested.trim().equalsIgnoreCase(l)))
                    .collect(Collectors.toCollection(LinkedHashSet::new));
        } else {
            activeLabels = allComparableLabels;
        }

        // --- Step 5: build comparison matrix ---
        List<Map<String, Object>> matrix = new ArrayList<>();

        for (String label : activeLabels) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("feature", label);

            for (Product product : products) {
                Object displayValue = product.specifications().stream()
                        .filter(s -> s.label().equalsIgnoreCase(label))
                        .findFirst()
                        .map(s -> {
                            if (s.unit() != null && !s.unit().isBlank()) {
                                return (Object) (s.value() + " " + s.unit());
                            }
                            return s.value();
                        })
                        .orElse("N/A");

                row.put(product.name(), displayValue);
            }

            matrix.add(row);
        }

        // --- Step 6: map summaries and wrap response ---
        List<ProductSummary> summaries = products.stream()
                .map(p -> new ProductSummary(
                        p.id(), p.name(), p.price(),
                        p.imageUrl(), p.rating(), p.category()))
                .collect(Collectors.toList());

        return new ComparisonResult(summaries, matrix);
    }
}
