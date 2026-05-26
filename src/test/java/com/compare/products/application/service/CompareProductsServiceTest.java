package com.compare.products.application.service;

import com.compare.products.application.exception.InvalidRequestException;
import com.compare.products.application.exception.ProductNotFoundException;
import com.compare.products.application.port.in.ComparisonResult;
import com.compare.products.application.port.out.ProductRepository;
import com.compare.products.domain.model.Product;
import com.compare.products.domain.model.Specification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link CompareProductsService}.
 *
 * We use Mockito to stub the ProductRepository so these tests are
 * purely in the application layer — no file I/O or Spring context needed.
 */
@ExtendWith(MockitoExtension.class)
class CompareProductsServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CompareProductsService service;

    // --- test fixtures ---

    private Product phoneA;
    private Product phoneB;

    @BeforeEach
    void setUp() {
        // Phone A: has RAM and Battery Capacity
        phoneA = new Product(
                "p4", "iPhone 15 Pro", "Apple flagship", 999.0,
                "https://example.com/iphone.jpg", 4.8, "Smartphone",
                List.of(
                        new Specification("RAM",              8,     "GB",  true),
                        new Specification("Battery Capacity", 3274,  "mAh", true),
                        new Specification("Color",            "Natural Titanium", null, false)
                )
        );

        // Phone B: has RAM and Battery Capacity with different values
        phoneB = new Product(
                "p5", "Samsung Galaxy S24 Ultra", "Samsung flagship", 1299.0,
                "https://example.com/samsung.jpg", 4.7, "Smartphone",
                List.of(
                        new Specification("RAM",              12,    "GB",  true),
                        new Specification("Battery Capacity", 5000,  "mAh", true),
                        new Specification("Color",            "Titanium Black", null, false)
                )
        );
    }

    // -----------------------------------------------------------------------
    // Test 1: compare returns all comparable specs when no label filter given
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("compare() returns all comparable specs when no label filter is provided")
    void compareReturnsAllComparableSpecsWhenNoLabelFilter() {
        // Arrange: repository returns our fixtures
        when(productRepository.findById("p4")).thenReturn(Optional.of(phoneA));
        when(productRepository.findById("p5")).thenReturn(Optional.of(phoneB));

        // Act: compare both products, no label filter
        ComparisonResult result = service.compare(List.of("p4", "p5"), List.of());

        // Assert: 2 summaries
        assertThat(result.products()).hasSize(2);
        assertThat(result.products().get(0).name()).isEqualTo("iPhone 15 Pro");

        // Assert: exactly 2 comparable rows (RAM + Battery Capacity; Color is excluded)
        List<Map<String, Object>> matrix = result.comparison();
        assertThat(matrix).hasSize(2);

        // First row must be RAM with correct values for each product
        Map<String, Object> ramRow = matrix.get(0);
        assertThat(ramRow.get("feature")).isEqualTo("RAM");
        assertThat(ramRow.get("iPhone 15 Pro")).isEqualTo("8 GB");
        assertThat(ramRow.get("Samsung Galaxy S24 Ultra")).isEqualTo("12 GB");

        // Second row must be Battery Capacity
        Map<String, Object> batteryRow = matrix.get(1);
        assertThat(batteryRow.get("feature")).isEqualTo("Battery Capacity");
        assertThat(batteryRow.get("iPhone 15 Pro")).isEqualTo("3274 mAh");
        assertThat(batteryRow.get("Samsung Galaxy S24 Ultra")).isEqualTo("5000 mAh");
    }

    // -----------------------------------------------------------------------
    // Test 2: compare throws ProductNotFoundException for unknown IDs
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("compare() throws ProductNotFoundException when an ID does not exist")
    void compareThrowsWhenProductNotFound() {
        // Arrange: "unknown-id" is not in the repository
        when(productRepository.findById("p4")).thenReturn(Optional.of(phoneA));
        when(productRepository.findById("unknown-id")).thenReturn(Optional.empty());

        // Act + Assert: expect a ProductNotFoundException
        assertThatThrownBy(() -> service.compare(List.of("p4", "unknown-id"), List.of()))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("unknown-id");
    }

    // -----------------------------------------------------------------------
    // Bonus test: empty ids must trigger InvalidRequestException (400)
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("compare() throws InvalidRequestException when ids list is empty")
    void compareThrowsWhenIdsIsEmpty() {
        assertThatThrownBy(() -> service.compare(List.of(), List.of()))
                .isInstanceOf(InvalidRequestException.class);
    }
}
