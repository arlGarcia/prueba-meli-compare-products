# Prompt de Ingeniería: Backend API - Item Comparison-V2

## Objective
Build a robust backend RESTful API designed to power a product comparison feature. The system must handle standard product data and specialized attributes for specific categories.

## Tech Stack Requirements
* **Language/Framework:** Java/Spring Boot.
* **Persistence:** Local data only (JSON file). No external cloud databases.
* **Design Pattern:** Clean Architecture

## Functional Requirements
### 1. Data Model
The product model should encapsulate essential information, including but not limited to the following attributes: ID, name, description, price, size, weight, and color. Additionally, certain products may require specialized information. For example, a smartphone should include specific details such as battery capacity, camera specifications, memory, storage capacity, brand, model version, and operating system.
A user should be able to query specific comparisons between items and ignore other fields. This will help them focus on the most relevant details for their analysis.

### 2. API Endpoints
• Build a RESTful API that returns details for multiple items to be compared.
• The API should provide fields such as product name, image URL, description, price, rating, and specifications.
• Include basic error handling and inline comments to explain your logic.

## Non-Functional Requirements
* **Error Handling:** Implement global exception handling (404 for missing items, 400 for invalid parameters).
* **Documentation:** Auto-generated Swagger/OpenAPI UI.
* **Code Quality:** Inline comments explaining logic and modular structure.
* **Testing:** Include at least two basic unit tests for the comparison logic.

## Deliverables
1.  **Source Code:** Following the requested stack.
2.  **Mock Data:** A `products.json` or equivalent with at least 5 items (including 2+ smartphones).
3.  **README.md:** Setup instructions, API documentation, and a brief architectural overview.