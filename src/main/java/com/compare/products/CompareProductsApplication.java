package com.compare.products;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Compare Products API.
 * Clean Architecture layers:
 *  domain → application → infrastructure ← interfaces
 */
@SpringBootApplication
public class CompareProductsApplication {

    public static void main(String[] args) {
        SpringApplication.run(CompareProductsApplication.class, args);
    }
}
