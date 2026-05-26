package com.compare.products.interfaces.rest;

import com.compare.products.application.port.in.ComparisonResult;
import com.compare.products.application.port.in.CompareProductsUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REST entry point for the product comparison feature.
 *
 * This class belongs to the interface layer; it translates HTTP concerns
 * (query params, status codes) into application-layer calls and back.
 * No business logic lives here — it all delegates to {@link CompareProductsUseCase}.
 */
@RestController
@RequestMapping("/api/v1")
@Tag(name = "Product Comparison", description = "Compare multiple products side-by-side by their specifications.")
public class ProductController {

    private final CompareProductsUseCase compareProductsUseCase;

    public ProductController(CompareProductsUseCase compareProductsUseCase) {
        this.compareProductsUseCase = compareProductsUseCase;
    }

    /**
     * Compare one or more products, optionally scoped to specific specification labels.
     *
     * Examples:
     *  GET /api/v1/compare?ids=p4,p5
     *  GET /api/v1/compare?ids=p4,p5&labels=RAM,Battery Capacity,Camera
     */
    @GetMapping("/compare")
    @Operation(
            summary = "Compare products",
            description = "Returns a comparison matrix for the requested products. " +
                    "Each row represents one specification label. " +
                    "Use the optional `labels` parameter to narrow the view.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Comparison matrix returned successfully",
                            content = @Content(mediaType = "application/json",
                                    examples = @ExampleObject(value = "{\"products\":[{\"id\":\"p4\",\"name\":\"iPhone\"}],\"comparison\":[{\"feature\":\"RAM\",\"iPhone\":\"8 GB\"}]}"))),
                    @ApiResponse(responseCode = "400", description = "Missing or invalid 'ids' parameter"),
                    @ApiResponse(responseCode = "404", description = "One or more product IDs not found")
            }
    )
    public ResponseEntity<ComparisonResult> compare(
            @Parameter(description = "Comma-separated product IDs to compare (required). Example: p4,p5",
                    required = true, example = "p4,p5")
            @RequestParam String ids,

            @Parameter(description = "Comma-separated specification labels to filter (optional). " +
                    "Omit to return all comparable specs. Example: RAM,Camera,Battery Capacity")
            @RequestParam(required = false) String labels
    ) {
        // Parse comma-separated strings into lists for the use case
        List<String> idList = parseCommaSeparated(ids);
        List<String> labelList = parseCommaSeparated(labels);

        // Delegate business logic entirely to the application layer
        ComparisonResult result = compareProductsUseCase.compare(idList, labelList);

        return ResponseEntity.ok(result);
    }

    // --- helpers ---

    /**
     * Splits a nullable comma-separated string into a trimmed list.
     * Returns an empty list if the input is null or blank.
     */
    private List<String> parseCommaSeparated(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }
}
