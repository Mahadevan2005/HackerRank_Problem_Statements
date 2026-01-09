# Java SpringBoot: Fix Pagination Bugs

In this project, there is an e-commerce platform's product catalog service that exposes a REST API for paginated product listings. The pagination implementation has multiple bugs causing incorrect results in production. The API supports standard pagination parameters but fails in several edge cases.

Here is an example of a pagination request:
```
GET /api/products?page=0&size=10&sortBy=price&sortDirection=desc
```

Here is an example of the expected response:
```json
{
  "content": [
    {"id": 1, "name": "Product A", "price": 99.99, "category": "Electronics"}
  ],
  "totalElements": 50,
  "totalPages": 5,
  "currentPage": 0,
  "pageSize": 10,
  "hasNext": true,
  "hasPrevious": false
}
```

The application has the following bugs that must be fixed:

**Bug 1 - Incorrect Offset Calculation:**
- Current implementation calculates page offset incorrectly
- Should use formula: `offset = page * size` where page is 0-indexed
- First page (page=0) should return items 0 to (size-1)

**Bug 2 - Edge Case Failures:**
- Requesting a page beyond available data throws an error instead of returning an empty list
- Size of 0 or negative values not handled properly (should default to 10)
- Negative page numbers not handled (should treat as page 0)

**Bug 3 - Sorting Issues:**
- Sort direction is not properly applied in some cases
- Invalid sort fields are not defaulting to `name`
- Case sensitivity in sort direction parsing causes failures

**Bug 4 - Metadata Inconsistencies:**
- `totalPages` calculation is incorrect for certain size values
- `hasNext` and `hasPrevious` flags are inaccurate
- Metadata does not match actual returned content

**Implementation Requirements:**
- Fix all bugs in `ProductService.getProducts()` method only.
- Do not modify controller, entity, repository, or test files.
- Do not change method signatures.
- Handle all edge cases gracefully without throwing exceptions.

**Pagination Specification:**
- Page numbers are 0-indexed (first page is 0)
- Default page: 0, default size: 10
- Offset calculation: `page * size`
- Pages beyond available data return empty list (not error)

**Sorting Specification:**
- Supported fields: `name`, `price`, `category` (default: `name`)
- Supported directions: `asc`, `desc` (default: `asc`)
- Invalid fields default to `name`
- Sort direction parsing is case-insensitive

**Response Metadata:**
- `totalElements`: total count of all products
- `totalPages`: calculated as `ceil(totalElements / size)`
- `currentPage`: the requested page number
- `pageSize`: the requested size
- `hasNext`: true if `currentPage < totalPages - 1`
- `hasPrevious`: true if `currentPage > 0`

**Edge Case Handling:**
- Page beyond data: return empty list with correct metadata
- Size = 0 or negative: treat as size = 10
- Negative page: treat as page = 0
- Null or invalid sortBy: default to `name`
- Null or invalid sortDirection: default to `asc`

**Example Scenarios:**

Given database with 25 products:

Request `page=0, size=10`: Returns products 1-10, `totalPages=3`, `hasNext=true`, `hasPrevious=false`

Request `page=2, size=10`: Returns products 21-25 (5 items), `totalPages=3`, `hasNext=false`, `hasPrevious=true`

Request `page=10, size=10`: Returns empty list, `totalPages=3`, `hasNext=false`

Request `page=-1, size=-5`: Treated as `page=0, size=10`, returns first 10 products

## Project Folder Structure
```
product-pagination-service/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── example/
│   │   │           └── pagination/
│   │   │               ├── PaginationApplication.java
│   │   │               ├── controller/
│   │   │               │   └── ProductController.java
│   │   │               ├── dto/
│   │   │               │   └── PageResponse.java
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
│                   └── pagination/
│                       └── service/
│                           └── ProductServiceTest.java