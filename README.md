# Compare Products API

A RESTful backend API built with **Java 17 + Spring Boot 3** that compares products of any category side-by-side. Data is stored locally in a JSON file. Architecture follows **Clean Architecture** principles.

---

## 🚀 Quick Start

> **Prerequisites:** Java 17+ — no system Maven required (Maven Wrapper included).

```bash
# Windows
.\mvnw.cmd spring-boot:run

# Verify it started
# http://localhost:8080/swagger-ui/index.html
```

---

## 📡 API Endpoint

### `GET /api/v1/compare`

Compares one or more products and returns a specification matrix.

| Parameter | Type   | Required | Description |
|-----------|--------|----------|-------------|
| `ids`     | String | ✅ Yes   | Comma-separated product IDs |
| `labels`  | String | ❌ No    | Comma-separated spec labels to filter. Omit for all specs. |

#### Example Requests

```bash
# Compare both smartphones — all specs
curl "http://localhost:8080/api/v1/compare?ids=p4,p5"

# Compare two phones — only RAM and Battery
curl "http://localhost:8080/api/v1/compare?ids=p4,p5&labels=RAM,Battery Capacity"

# Compare laptop vs smartwatch
curl "http://localhost:8080/api/v1/compare?ids=p1,p3"
```

#### Example Response

```json
[
  { "feature": "RAM",              "iPhone 15 Pro": "8 GB",    "Samsung Galaxy S24 Ultra": "12 GB" },
  { "feature": "Battery Capacity", "iPhone 15 Pro": "3274 mAh", "Samsung Galaxy S24 Ultra": "5000 mAh" }
]
```

#### Error Responses

| Status | Scenario |
|--------|----------|
| `400`  | Missing `ids` parameter, or empty list |
| `404`  | One or more product IDs not found |

---

## 📦 Mock Data (`products.json`)

| ID  | Name                   | Category   |
|-----|------------------------|------------|
| p1  | Dell XPS 15            | Laptop     |
| p2  | Sony WH-1000XM5        | Headphones |
| p3  | Apple Watch Series 9   | Smartwatch |
| p4  | iPhone 15 Pro          | Smartphone |
| p5  | Samsung Galaxy S24 Ultra | Smartphone |

---

## 🏗️ Architecture

```
Clean Architecture Layers
─────────────────────────────────────────────────────────
 Domain          │ Product.java, Specification.java
                 │ Pure Java records — no framework deps
─────────────────┤
 Application     │ CompareProductsUseCase (input port)
                 │ ProductRepository (output port)
                 │ CompareProductsService (algorithm)
─────────────────┤
 Infrastructure  │ JsonProductRepository
                 │ (reads products.json, caches in-memory)
─────────────────┤
 Interface       │ ProductController (REST)
                 │ GlobalExceptionHandler
                 │ OpenApiConfig (Swagger UI)
─────────────────────────────────────────────────────────
```

**Dependency rule:** each layer only depends on the layer above it.  
The infrastructure and interface layers point *inward* toward the application layer — never the other way around.

### Key Design Decisions

- **Generic `Specification` model** — No product subclasses. Any product category is supported by adding specifications to `products.json` without touching Java code.
- **`isComparable` flag** — Decorative specs (e.g. "Color") are stored but excluded from comparison by default.
- **`unit` field** — Values are formatted as `"8 GB"` or `"3274 mAh"` automatically when a unit is present.
- **`N/A` fallback** — If a product lacks a spec that another product has, it shows `"N/A"` in the matrix.

---

## 🧪 Tests

```bash
.\mvnw.cmd test
```

Three unit tests in `CompareProductsServiceTest` cover:
1. Full matrix output with formatted values and "N/A" fallback
2. `404 ProductNotFoundException` for unknown IDs
3. `400 InvalidRequestException` for empty ID list

---

## 📖 Swagger UI

After starting the application, open:

```
http://localhost:8080/swagger-ui/index.html
```

The UI documents all parameters, shows example responses, and lets you try the API interactively.
