# Test Case Specification
## Product Search API

## Coverage Matrix

| ID | Title | Type | Priority | Feature |
|----|-------|------|----------|---------|
| TC-01 | Search by Name Only | Functional | P0 | Search |
| TC-02 | Filter by Category Only | Functional | P0 | Category filter |
| TC-03 | Filter by Price Range | Functional | P0 | Price filter |
| TC-04 | Search + Category Combined | Functional | P0 | Combined filters |
| TC-05 | All Filters Combined | Functional | P0 | Combined filters |
| TC-06 | Sort by Name Ascending | Functional | P0 | Sorting |
| TC-07 | Sort by Name Descending | Functional | P0 | Sorting |
| TC-08 | Sort by Price Ascending | Functional | P0 | Sorting |
| TC-09 | Sort by Price Descending | Functional | P0 | Sorting |
| TC-10 | No Parameters (All Products) | Functional | P0 | Default behavior |
| TC-11 | Case Insensitive Search | Validation | P0 | Search |
| TC-12 | No Results Found | Edge Case | P1 | Empty results |
| TC-13 | Empty Search Term | Edge Case | P1 | Parameter handling |
| TC-14 | Null Parameters | Edge Case | P0 | Parameter handling |
| TC-15 | Invalid Sort Field | Validation | P1 | Default handling |
| TC-16 | Invalid Sort Direction | Validation | P1 | Default handling |
| TC-17 | MinPrice Only | Edge Case | P1 | Price filter |
| TC-18 | MaxPrice Only | Edge Case | P1 | Price filter |
| TC-19 | Price Boundary Values | Boundary | P1 | Price filter |
| TC-20 | Applied Filters Metadata | Metadata | P0 | Response format |

**Coverage:** 20 test cases | Functional: 10 | Validation: 3 | Edge Case: 5 | Boundary: 1 | Metadata: 1

---

## Test Cases

### TC-01: Search by Name Only
| Field | Value |
|-------|-------|
| **Type** | Functional |
| **Purpose** | Verify name search returns matching products |
| **Setup** | Database with products including "Laptop Pro", "Gaming Laptop", "Desk" |
| **Input** | `GET /api/products/search?search=laptop` |
| **Expected** | Returns products containing "laptop" in name, `totalResults` matches count, sorted by name ascending |
| **Validates** | Basic search functionality |

---

### TC-02: Filter by Category Only
| Field | Value |
|-------|-------|
| **Type** | Functional |
| **Purpose** | Verify category filter returns only specified category |
| **Setup** | Database with products in Electronics, Furniture, Sports categories |
| **Input** | `GET /api/products/search?category=Electronics` |
| **Expected** | Returns only Electronics products, `totalResults` matches, default sort by name |
| **Validates** | Category filtering |

---

### TC-03: Filter by Price Range
| Field | Value |
|-------|-------|
| **Type** | Functional |
| **Purpose** | Verify price range filter works correctly |
| **Setup** | Database with products priced $19.99 to $1299.99 |
| **Input** | `GET /api/products/search?minPrice=100&maxPrice=500` |
| **Expected** | Returns only products with price >= 100 AND price <= 500, boundaries inclusive |
| **Validates** | Price range filtering with inclusive boundaries |

---

### TC-04: Search + Category Combined
| Field | Value |
|-------|-------|
| **Type** | Functional |
| **Purpose** | Verify combining search and category filter |
| **Setup** | Database with mixed products |
| **Input** | `GET /api/products/search?search=pro&category=Electronics` |
| **Expected** | Returns Electronics products with "pro" in name, AND logic applied |
| **Validates** | Filter combination with AND logic |

---

### TC-05: All Filters Combined
| Field | Value |
|-------|-------|
| **Type** | Functional |
| **Purpose** | Verify all filters work together |
| **Setup** | Database with 50 products |
| **Input** | `GET /api/products/search?search=desk&category=Furniture&minPrice=50&maxPrice=300&sortBy=price&sortDirection=asc` |
| **Expected** | Returns Furniture products with "desk" in name, priced $50-$300, sorted by price ascending |
| **Validates** | All filters combined with sorting |

---

### TC-06: Sort by Name Ascending
| Field | Value |
|-------|-------|
| **Type** | Functional |
| **Purpose** | Verify name sorting ascending works |
| **Setup** | Database with products: "Zebra", "Apple", "Monitor" |
| **Input** | `GET /api/products/search?sortBy=name&sortDirection=asc` |
| **Expected** | Results ordered: Apple, Monitor, Zebra (alphabetical) |
| **Validates** | Name sorting ascending |

---

### TC-07: Sort by Name Descending
| Field | Value |
|-------|-------|
| **Type** | Functional |
| **Purpose** | Verify name sorting descending works |
| **Setup** | Database with products: "Zebra", "Apple", "Monitor" |
| **Input** | `GET /api/products/search?sortBy=name&sortDirection=desc` |
| **Expected** | Results ordered: Zebra, Monitor, Apple (reverse alphabetical) |
| **Validates** | Name sorting descending |

---

### TC-08: Sort by Price Ascending
| Field | Value |
|-------|-------|
| **Type** | Functional |
| **Purpose** | Verify price sorting ascending works |
| **Setup** | Database with products priced $99, $199, $49 |
| **Input** | `GET /api/products/search?sortBy=price&sortDirection=asc` |
| **Expected** | Results ordered: $49, $99, $199 (lowest to highest) |
| **Validates** | Price sorting ascending |

---

### TC-09: Sort by Price Descending
| Field | Value |
|-------|-------|
| **Type** | Functional |
| **Purpose** | Verify price sorting descending works |
| **Setup** | Database with products priced $99, $199, $49 |
| **Input** | `GET /api/products/search?sortBy=price&sortDirection=desc` |
| **Expected** | Results ordered: $199, $99, $49 (highest to lowest) |
| **Validates** | Price sorting descending |

---

### TC-10: No Parameters (All Products)
| Field | Value |
|-------|-------|
| **Type** | Functional |
| **Purpose** | Verify default behavior with no parameters |
| **Setup** | Database with 50 products |
| **Input** | `GET /api/products/search` |
| **Expected** | Returns all 50 products, sorted by name ascending, `totalResults=50` |
| **Validates** | Default behavior and backward compatibility |

---

### TC-11: Case Insensitive Search
| Field | Value |
|-------|-------|
| **Type** | Validation |
| **Purpose** | Verify search is case-insensitive |
| **Setup** | Database with product "Laptop Pro" |
| **Input** | Scenarios: `search=laptop`, `search=LAPTOP`, `search=LaPtOp` |
| **Expected** | All return "Laptop Pro", case variants produce same results |
| **Validates** | Case-insensitive search implementation |

---

### TC-12: No Results Found
| Field | Value |
|-------|-------|
| **Type** | Edge Case |
| **Purpose** | Verify empty results handled gracefully |
| **Setup** | Database with 50 products (none match filter) |
| **Input** | `GET /api/products/search?search=nonexistentproduct` |
| **Expected** | Returns empty list `[]`, `totalResults=0`, no error thrown |
| **Validates** | Empty result handling |

---

### TC-13: Empty Search Term
| Field | Value |
|-------|-------|
| **Type** | Edge Case |
| **Purpose** | Verify empty string treated as no search |
| **Setup** | Database with 50 products |
| **Input** | `GET /api/products/search?search=` (empty string) or `search=   ` (whitespace) |
| **Expected** | Returns all products (treat as null/no filter) |
| **Validates** | Empty parameter handling |

---

### TC-14: Null Parameters
| Field | Value |
|-------|-------|
| **Type** | Edge Case |
| **Purpose** | Verify null parameters don't cause errors |
| **Setup** | Database with products |
| **Input** | `GET /api/products/search` (no query params, all null internally) |
| **Expected** | Returns all products, no NullPointerException |
| **Validates** | Null safety |

---

### TC-15: Invalid Sort Field
| Field | Value |
|-------|-------|
| **Type** | Validation |
| **Purpose** | Verify invalid sortBy defaults to name |
| **Setup** | Database with products |
| **Input** | `GET /api/products/search?sortBy=invalidfield` |
| **Expected** | Results sorted by name (default), no error |
| **Validates** | Default sort field fallback |

---

### TC-16: Invalid Sort Direction
| Field | Value |
|-------|-------|
| **Type** | Validation |
| **Purpose** | Verify invalid sortDirection defaults to asc |
| **Setup** | Database with products |
| **Input** | `GET /api/products/search?sortBy=price&sortDirection=invalid` |
| **Expected** | Results sorted ascending (default), no error |
| **Validates** | Default sort direction fallback |

---

### TC-17: MinPrice Only
| Field | Value |
|-------|-------|
| **Type** | Edge Case |
| **Purpose** | Verify minPrice without maxPrice works |
| **Setup** | Database with products priced $50, $150, $500 |
| **Input** | `GET /api/products/search?minPrice=100` |
| **Expected** | Returns products >= $100, maxPrice treated as infinity |
| **Validates** | Partial price range (lower bound only) |

---

### TC-18: MaxPrice Only
| Field | Value |
|-------|-------|
| **Type** | Edge Case |
| **Purpose** | Verify maxPrice without minPrice works |
| **Setup** | Database with products priced $50, $150, $500 |
| **Input** | `GET /api/products/search?maxPrice=200` |
| **Expected** | Returns products <= $200, minPrice treated as 0 |
| **Validates** | Partial price range (upper bound only) |

---

### TC-19: Price Boundary Values
| Field | Value |
|-------|-------|
| **Type** | Boundary |
| **Purpose** | Verify price boundaries are inclusive |
| **Setup** | Database with products priced exactly $100, $200, $300 |
| **Input** | `GET /api/products/search?minPrice=100&maxPrice=300` |
| **Expected** | Returns products priced $100, $200, $300 (both boundaries included) |
| **Validates** | Inclusive boundary behavior |

---

### TC-20: Applied Filters Metadata
| Field | Value |
|-------|-------|
| **Type** | Metadata |
| **Purpose** | Verify appliedFilters in response is accurate |
| **Setup** | Database with products |
| **Input** | `GET /api/products/search?search=desk&category=Furniture&minPrice=50&maxPrice=200` |
| **Expected** | Response includes `appliedFilters` map with all parameters (including defaults for sortBy/sortDirection) |
| **Validates** | Response metadata accuracy |

---

## Filter Combination Logic

### AND Logic Between Filters
```
Products returned must satisfy ALL conditions:
- Name contains search term (if search provided)
- Category equals specified category (if category provided)
- Price >= minPrice AND price <= maxPrice (always applied with defaults)
```

### Parameter Handling
| Parameter | Value | Treatment |
|-----------|-------|-----------|
| search | null | No search filter applied |
| search | "" (empty) | Treated as null |
| search | "laptop" | Filter where name contains "laptop" |
| category | null | No category filter applied |
| category | "Electronics" | Filter where category = "Electronics" |
| minPrice | null | Treated as 0.0 |
| maxPrice | null | Treated as Double.MAX_VALUE |
| sortBy | null | Default to "name" |
| sortBy | invalid | Default to "name" |
| sortDirection | null | Default to "asc" |
| sortDirection | invalid | Default to "asc" |

---

## Query Examples

### Example 1: Search Only
```
Request: GET /api/products/search?search=phone

JPQL: WHERE LOWER(name) LIKE LOWER('%phone%')
```

### Example 2: Category + Price
```
Request: GET /api/products/search?category=Electronics&minPrice=100&maxPrice=500

JPQL: WHERE category = 'Electronics' AND price >= 100 AND price <= 500
```

### Example 3: All Filters
```
Request: GET /api/products/search?search=laptop&category=Electronics&minPrice=500&maxPrice=2000&sortBy=price&sortDirection=desc

JPQL: WHERE LOWER(name) LIKE LOWER('%laptop%') 
      AND category = 'Electronics' 
      AND price >= 500 
      AND price <= 2000
      ORDER BY price DESC
```

---

## Expected Response Structure

### Successful Search
```json
{
  "products": [
    {
      "id": 1,
      "name": "Laptop Pro",
      "category": "Electronics",
      "price": 1299.99,
      "description": "High-performance laptop"
    }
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

### No Results
```json
{
  "products": [],
  "totalResults": 0,
  "appliedFilters": {
    "search": "nonexistent",
    "minPrice": 0.0,
    "sortBy": "name",
    "sortDirection": "asc"
  }
}
```

---

## Sort Combinations

| Sort By | Direction | Expected Order |
|---------|-----------|----------------|
| name | asc | A → Z |
| name | desc | Z → A |
| price | asc | Low → High |
| price | desc | High → Low |

---

## Test Execution

**Phase 1 (Individual Filters):** TC-01, TC-02, TC-03  
**Phase 2 (Combined Filters):** TC-04, TC-05  
**Phase 3 (Sorting):** TC-06, TC-07, TC-08, TC-09  
**Phase 4 (Edge Cases):** TC-10, TC-11, TC-12, TC-13, TC-14, TC-17, TC-18, TC-19  
**Phase 5 (Validation & Metadata):** TC-15, TC-16, TC-20

**Pass Criteria:** Minimum 17/20 test cases must pass  
**Excellent:** All 20 test cases pass with clean implementation

---

## Scoring Rubric

| Category | Points | Criteria |
|----------|--------|----------|
| Individual Filters | 25 | TC-01, TC-02, TC-03 pass (search, category, price) |
| Combined Filters | 20 | TC-04, TC-05 pass (AND logic implementation) |
| Sorting | 20 | TC-06, TC-07, TC-08, TC-09 pass (all sort combinations) |
| Edge Cases & Validation | 25 | TC-10 through TC-19 pass (defaults, nulls, boundaries) |
| Metadata & Response Format | 10 | TC-20 passes (correct response structure) |

**Total:** 100 points | **Pass:** 70+ | **Excellent:** 90+

---

## Implementation Hints

### Repository Query Method
```java
@Query("SELECT p FROM Product p WHERE " +
       "(:search IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
       "(:category IS NULL OR p.category = :category) AND " +
       "p.price >= :minPrice AND p.price <= :maxPrice")
List<Product> searchProducts(
    @Param("search") String search,
    @Param("category") String category,
    @Param("minPrice") Double minPrice,
    @Param("maxPrice") Double maxPrice
);
```

### Service Parameter Handling
```java
if (search != null && search.trim().isEmpty()) search = null;
if (minPrice == null) minPrice = 0.0;
if (maxPrice == null) maxPrice = Double.MAX_VALUE;
if (!Arrays.asList("name", "price").contains(sortBy)) sortBy = "name";
if (!Arrays.asList("asc", "desc").contains(sortDirection)) sortDirection = "asc";
```

### Sorting Implementation
```java
Comparator<Product> comparator;
if ("price".equals(sortBy)) {
    comparator = Comparator.comparing(Product::getPrice);
} else {
    comparator = Comparator.comparing(Product::getName);
}
if ("desc".equals(sortDirection)) {
    comparator = comparator.reversed();
}
products.sort(comparator);
```