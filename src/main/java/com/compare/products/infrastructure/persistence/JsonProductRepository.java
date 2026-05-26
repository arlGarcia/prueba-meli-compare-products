package com.compare.products.infrastructure.persistence;

import com.compare.products.application.port.out.ProductRepository;
import com.compare.products.domain.model.Product;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

/**
 * Infrastructure adapter that reads products from a local JSON file.
 *
 * Clean Architecture concern: this class is the only one that "knows" where
 * and how product data is stored. The application layer is completely unaware
 * of JSON files; it only interacts with the ProductRepository interface.
 *
 * The data is loaded once at startup and cached in a LinkedHashMap to
 * preserve insertion order and achieve O(1) look-ups by ID.
 */
@Repository
public class JsonProductRepository implements ProductRepository {

    // In-memory cache: id → Product, populated once on startup via @PostConstruct
    private final Map<String, Product> productCache = new LinkedHashMap<>();

    private final ObjectMapper objectMapper;

    public JsonProductRepository(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Loads products.json from the classpath into memory.
     * Runs once after Spring injects all dependencies.
     */
    @PostConstruct
    void loadProducts() throws IOException {
        // Spring's ClassPathResource resolves files inside src/main/resources/
        InputStream inputStream = new ClassPathResource("products.json").getInputStream();

        // Deserialize the JSON array into a List<Product>
        List<Product> products = objectMapper.readValue(
                inputStream,
                new TypeReference<List<Product>>() {}
        );

        // Index by ID for fast retrieval
        products.forEach(p -> productCache.put(p.id(), p));
    }

    @Override
    public Optional<Product> findById(String id) {
        // Return empty Optional if the ID is not in the cache
        return Optional.ofNullable(productCache.get(id));
    }

    @Override
    public List<Product> findAll() {
        // Return an unmodifiable view; callers should not mutate the cache
        return Collections.unmodifiableList(new ArrayList<>(productCache.values()));
    }
}
