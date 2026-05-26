package com.compare.products.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI 3 configuration.
 * The UI is auto-served at: http://localhost:8080/swagger-ui/index.html
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI compareProductsOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Product Comparison API")
                        .version("1.0.0")
                        .description("""
                                RESTful API for comparing products of any category side-by-side.
                                
                                Built with Clean Architecture:
                                - **Domain**: Product and Specification records (no inheritance hierarchy)
                                - **Application**: CompareProductsUseCase + CompareProductsService
                                - **Infrastructure**: JSON file repository (easily swappable)
                                - **Interface**: REST layer with Swagger documentation
                                """)
                        .contact(new Contact()
                                .name("Compare Products")
                                .email("dev@compareproducts.com"))
                        .license(new License()
                                .name("MIT License")));
    }
}
