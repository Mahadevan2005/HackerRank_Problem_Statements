# Java SpringBoot: Product Search API

In this project, there is an e-commerce platform's product catalog API that currently returns all products without search or filtering capabilities. Business requirements demand the ability to search by name, filter by category and price range, and sort results while maintaining backward compatibility.

---

## API Specifications

### Endpoint
```
GET /api/products/search
```

### Query Parameters
| Parameter | Type | Required | Default | Description |
|-----------|------|----------|---------|-------------|
| search | String | No | - | Search term for product name |
| category | String | No | - | Filter by category |
| minPrice | Double | No | 0 | Minimum price (inclusive) |
| maxPrice | Double | No | ∞ | Maximum price (inclusive) |
| sortBy | String | No | name | Sort field: "name" or "price" |
| sortDirection | String | No | asc | Sort direction: "asc" or "desc" |
---

Here is an example of a search request:
```
GET /api/products/search?search=laptop&category=Electronics&minPrice=500&maxPrice=2000&sortBy=price&sortDirection=desc
```
---

Here is an example of the expected response:
```json
{
  "products": [
    {"id": 1, "name": "Laptop Pro", "category": "Electronics", "price": 1299.99, "description": "..."}
  ],
  "totalResults": 1,
  "appliedFilters": {
    "search": "laptop",
    "category": "Electronics",
    "minPrice": 500.0,
    "maxPrice": 2000.0,
    "sortBy": "price",
    "sortDirection": "desc"
  }
}
```

The application should adhere to the following implementation requirements:

**Extend the ProductRepository:**
- Add query method: `findByNameContainingIgnoreCase(String name)` for case-insensitive name search
- Add query method: `findByCategory(String category)` for category filtering
- Add query method: `findByPriceBetween(Double minPrice, Double maxPrice)` for price range
- Create custom `@Query` method that combines all filters using JPQL with parameters for search, category, minPrice, maxPrice

**Implement ProductService search method:**
- Method signature: `searchProducts(String search, String category, Double minPrice, Double maxPrice, String sortBy, String sortDirection)`
- Handle null parameters as "no filter applied"
- Default minPrice to 0.0 if null, maxPrice to Double.MAX_VALUE if null
- Combine filters using AND logic
- Sort results by specified field (name or price) and direction (asc or desc)
- Return `SearchResultDTO` containing products list, totalResults count, and appliedFilters map

**Add ProductController endpoint:**
- Endpoint: `GET /api/products/search`
- All query parameters optional except sortBy (default: "name") and sortDirection (default: "asc")
- Parameters: search, category, minPrice, maxPrice, sortBy, sortDirection

**Create SearchResultDTO:**
- Fields: `List<Product> products`, `int totalResults`, `Map<String, Object> appliedFilters`

**Filter Combination Logic:**
When multiple filters provided, use AND condition:
- Search: `WHERE name LIKE '%search%'` (case-insensitive) OR search is null
- Category: `AND category = 'category'` OR category is null  
- Price: `AND price >= minPrice AND price <= maxPrice`

**Sorting:**
- Supported fields: "name", "price" (default: "name")
- Supported directions: "asc", "desc" (default: "asc")
- Invalid sortBy defaults to "name", invalid sortDirection defaults to "asc"

**Default Behavior:**
- No parameters: return all products sorted by name ascending
- Empty search term: treat as null (no search filter)
- Invalid sort parameters: use defaults
- No results: return empty list with totalResults=0 (not error)

**Example Queries:**

Search only: `GET /api/products/search?search=phone` returns all products with "phone" in name

Category only: `GET /api/products/search?category=Electronics` returns all Electronics products

Price range: `GET /api/products/search?minPrice=100&maxPrice=500` returns products priced $100-$500

Combined: `GET /api/products/search?search=desk&category=Furniture&maxPrice=300&sortBy=price&sortDirection=asc` returns Furniture products with "desk" in name, under $300, sorted by price low to high

**Implementation Requirements:**
- Modify `ProductRepository.java` to add query methods including custom @Query
- Modify `ProductService.java` to implement searchProducts method
- Modify `ProductController.java` to add /search endpoint
- Create `SearchResultDTO.java` with required fields
- Use Spring Data JPA query derivation and @Query annotation
- Handle null/empty parameters gracefully
- Case-insensitive name search
- Do not modify Product entity, tests, or database files
---

## Project Folder Structure
```
product-search-service/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── example/
│   │   │           └── productsearch/
│   │   │               ├── ProductSearchApplication.java
│   │   │               ├── controller/
│   │   │               │   └── ProductController.java
│   │   │               ├── dto/
│   │   │               │   └── SearchResultDTO.java
│   │   │               ├── entity/
│   │   │               │   └── Product.java
│   │   │               ├── repository/
│   │   │               │   └── ProductRepository.java
│   │   │               └── service/
│   │   │                   └── ProductService.java
│   │   └── resources/
│   │       ├── application.yml
│   │       └── data.sql
│   └── test/
│       └── java/
│           └── com/
│               └── example/
│                   └── productsearch/
│                       └── service/
│                           └── ProductServiceTest.java