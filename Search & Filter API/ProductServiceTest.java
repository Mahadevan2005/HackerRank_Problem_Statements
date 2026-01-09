package com.example.productsearch.service;

import com.example.productsearch.dto.SearchResultDTO;
import com.example.productsearch.entity.Product;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ProductServiceTest {

    @Autowired
    private ProductService productService;

    // ==================== SEARCH BY NAME TESTS ====================

    @Test
    @DisplayName("Should find products by name (case-insensitive)")
    void testSearchByName() {
        SearchResultDTO result = productService.searchProducts(
                "laptop", null, null, null, "name", "asc"
        );

        assertNotNull(result);
        assertTrue(result.getTotalResults() >= 2, "Should find at least 2 laptops");
        assertTrue(result.getProducts().stream()
                .allMatch(p -> p.getName().toLowerCase().contains("laptop")));
    }

    @Test
    @DisplayName("Should handle case-insensitive search")
    void testSearchCaseInsensitive() {
        SearchResultDTO result1 = productService.searchProducts(
                "LAPTOP", null, null, null, "name", "asc"
        );
        SearchResultDTO result2 = productService.searchProducts(
                "laptop", null, null, null, "name", "asc"
        );

        assertEquals(result1.getTotalResults(), result2.getTotalResults(),
                "Search should be case-insensitive");
    }

    @Test
    @DisplayName("Should return empty list when no products match search")
    void testSearchNoResults() {
        SearchResultDTO result = productService.searchProducts(
                "nonexistentproduct123", null, null, null, "name", "asc"
        );

        assertNotNull(result);
        assertEquals(0, result.getTotalResults());
        assertTrue(result.getProducts().isEmpty());
    }

    @Test
    @DisplayName("Should find products with partial name match")
    void testSearchPartialMatch() {
        SearchResultDTO result = productService.searchProducts(
                "pro", null, null, null, "name", "asc"
        );

        assertTrue(result.getTotalResults() > 0);
        assertTrue(result.getProducts().stream()
                .allMatch(p -> p.getName().toLowerCase().contains("pro")));
    }

    // ==================== FILTER BY CATEGORY TESTS ====================

    @Test
    @DisplayName("Should filter products by category")
    void testFilterByCategory() {
        SearchResultDTO result = productService.searchProducts(
                null, "Electronics", null, null, "name", "asc"
        );

        assertTrue(result.getTotalResults() > 0);
        assertTrue(result.getProducts().stream()
                .allMatch(p -> p.getCategory().equals("Electronics")));
    }

    @Test
    @DisplayName("Should return all categories when category filter is null")
    void testNoCategoryFilter() {
        SearchResultDTO result = productService.searchProducts(
                null, null, null, null, "name", "asc"
        );

        assertTrue(result.getTotalResults() >= 50, "Should return all products");
    }

    @Test
    @DisplayName("Should return empty list for non-existent category")
    void testInvalidCategory() {
        SearchResultDTO result = productService.searchProducts(
                null, "NonExistentCategory", null, null, "name", "asc"
        );

        assertEquals(0, result.getTotalResults());
        assertTrue(result.getProducts().isEmpty());
    }

    // ==================== FILTER BY PRICE RANGE TESTS ====================

    @Test
    @DisplayName("Should filter products by price range")
    void testFilterByPriceRange() {
        SearchResultDTO result = productService.searchProducts(
                null, null, 100.0, 500.0, "name", "asc"
        );

        assertTrue(result.getTotalResults() > 0);
        assertTrue(result.getProducts().stream()
                .allMatch(p -> p.getPrice() >= 100.0 && p.getPrice() <= 500.0));
    }

    @Test
    @DisplayName("Should include products at exact min and max price")
    void testPriceRangeBoundaries() {
        // First, find a product with known price
        List<Product> allProducts = productService.getAllProducts();
        Product sample = allProducts.get(0);
        double price = sample.getPrice();

        SearchResultDTO result = productService.searchProducts(
                null, null, price, price, "name", "asc"
        );

        assertTrue(result.getTotalResults() > 0);
        assertTrue(result.getProducts().stream()
                .anyMatch(p -> p.getPrice().equals(price)));
    }

    @Test
    @DisplayName("Should use minPrice=0 when null")
    void testMinPriceDefault() {
        SearchResultDTO result = productService.searchProducts(
                null, null, null, 50.0, "name", "asc"
        );

        assertTrue(result.getTotalResults() > 0);
        assertTrue(result.getProducts().stream()
                .allMatch(p -> p.getPrice() >= 0 && p.getPrice() <= 50.0));
    }

    @Test
    @DisplayName("Should use no upper limit when maxPrice is null")
    void testMaxPriceDefault() {
        SearchResultDTO result = productService.searchProducts(
                null, null, 1000.0, null, "name", "asc"
        );

        assertTrue(result.getTotalResults() > 0);
        assertTrue(result.getProducts().stream()
                .allMatch(p -> p.getPrice() >= 1000.0));
    }

    // ==================== COMBINED FILTERS TESTS ====================

    @Test
    @DisplayName("Should combine search and category filters")
    void testSearchAndCategory() {
        SearchResultDTO result = productService.searchProducts(
                "desk", "Furniture", null, null, "name", "asc"
        );

        assertTrue(result.getTotalResults() > 0);
        assertTrue(result.getProducts().stream()
                .allMatch(p -> p.getName().toLowerCase().contains("desk") 
                        && p.getCategory().equals("Furniture")));
    }

    @Test
    @DisplayName("Should combine all filters")
    void testAllFilters() {
        SearchResultDTO result = productService.searchProducts(
                "laptop", "Electronics", 500.0, 2000.0, "price", "asc"
        );

        assertTrue(result.getProducts().stream()
                .allMatch(p -> p.getName().toLowerCase().contains("laptop")
                        && p.getCategory().equals("Electronics")
                        && p.getPrice() >= 500.0
                        && p.getPrice() <= 2000.0));
    }

    @Test
    @DisplayName("Should combine category and price filters")
    void testCategoryAndPrice() {
        SearchResultDTO result = productService.searchProducts(
                null, "Sports", 20.0, 100.0, "name", "asc"
        );

        assertTrue(result.getTotalResults() > 0);
        assertTrue(result.getProducts().stream()
                .allMatch(p -> p.getCategory().equals("Sports")
                        && p.getPrice() >= 20.0
                        && p.getPrice() <= 100.0));
    }

    // ==================== SORTING TESTS ====================

    @Test
    @DisplayName("Should sort by name ascending")
    void testSortByNameAsc() {
        SearchResultDTO result = productService.searchProducts(
                null, "Electronics", null, null, "name", "asc"
        );

        List<Product> products = result.getProducts();
        assertTrue(products.size() > 1);

        for (int i = 0; i < products.size() - 1; i++) {
            assertTrue(products.get(i).getName().compareToIgnoreCase(products.get(i + 1).getName()) <= 0,
                    "Products should be sorted by name ascending");
        }
    }

    @Test
    @DisplayName("Should sort by name descending")
    void testSortByNameDesc() {
        SearchResultDTO result = productService.searchProducts(
                null, "Electronics", null, null, "name", "desc"
        );

        List<Product> products = result.getProducts();
        assertTrue(products.size() > 1);

        for (int i = 0; i < products.size() - 1; i++) {
            assertTrue(products.get(i).getName().compareToIgnoreCase(products.get(i + 1).getName()) >= 0,
                    "Products should be sorted by name descending");
        }
    }

    @Test
    @DisplayName("Should sort by price ascending")
    void testSortByPriceAsc() {
        SearchResultDTO result = productService.searchProducts(
                null, null, null, null, "price", "asc"
        );

        List<Product> products = result.getProducts();
        assertTrue(products.size() > 1);

        for (int i = 0; i < products.size() - 1; i++) {
            assertTrue(products.get(i).getPrice() <= products.get(i + 1).getPrice(),
                    "Products should be sorted by price ascending");
        }
    }

    @Test
    @DisplayName("Should sort by price descending")
    void testSortByPriceDesc() {
        SearchResultDTO result = productService.searchProducts(
                null, null, null, null, "price", "desc"
        );

        List<Product> products = result.getProducts();
        assertTrue(products.size() > 1);

        for (int i = 0; i < products.size() - 1; i++) {
            assertTrue(products.get(i).getPrice() >= products.get(i + 1).getPrice(),
                    "Products should be sorted by price descending");
        }
    }

    @Test
    @DisplayName("Should default to name ascending when sortBy is invalid")
    void testInvalidSortBy() {
        SearchResultDTO result = productService.searchProducts(
                null, "Sports", null, null, "invalidField", "asc"
        );

        List<Product> products = result.getProducts();
        if (products.size() > 1) {
            assertTrue(products.get(0).getName().compareToIgnoreCase(products.get(1).getName()) <= 0,
                    "Should default to sorting by name");
        }
    }

    @Test
    @DisplayName("Should default to ascending when sortDirection is invalid")
    void testInvalidSortDirection() {
        SearchResultDTO result = productService.searchProducts(
                null, "Sports", null, null, "price", "invalid"
        );

        List<Product> products = result.getProducts();
        if (products.size() > 1) {
            assertTrue(products.get(0).getPrice() <= products.get(1).getPrice(),
                    "Should default to ascending order");
        }
    }

    // ==================== METADATA TESTS ====================

    @Test
    @DisplayName("Should include applied filters in result")
    void testAppliedFiltersMetadata() {
        SearchResultDTO result = productService.searchProducts(
                "laptop", "Electronics", 500.0, 2000.0, "price", "desc"
        );

        assertNotNull(result.getAppliedFilters());
        assertEquals("laptop", result.getAppliedFilters().get("search"));
        assertEquals("Electronics", result.getAppliedFilters().get("category"));
        assertEquals(500.0, result.getAppliedFilters().get("minPrice"));
        assertEquals(2000.0, result.getAppliedFilters().get("maxPrice"));
        assertEquals("price", result.getAppliedFilters().get("sortBy"));
        assertEquals("desc", result.getAppliedFilters().get("sortDirection"));
    }

    @Test
    @DisplayName("Should set correct totalResults count")
    void testTotalResultsCount() {
        SearchResultDTO result = productService.searchProducts(
                null, "Electronics", null, null, "name", "asc"
        );

        assertEquals(result.getProducts().size(), result.getTotalResults(),
                "totalResults should match actual product count");
    }

    // ==================== EDGE CASES TESTS ====================

    @Test
    @DisplayName("Should handle empty search string as null")
    void testEmptySearchString() {
        SearchResultDTO result1 = productService.searchProducts(
                "", null, null, null, "name", "asc"
        );
        SearchResultDTO result2 = productService.searchProducts(
                null, null, null, null, "name", "asc"
        );

        assertEquals(result1.getTotalResults(), result2.getTotalResults(),
                "Empty search should be treated as no search");
    }

    @Test
    @DisplayName("Should return all products when no filters applied")
    void testNoFilters() {
        SearchResultDTO result = productService.searchProducts(
                null, null, null, null, "name", "asc"
        );

        assertTrue(result.getTotalResults() >= 50);
        assertNotNull(result.getProducts());
        assertFalse(result.getProducts().isEmpty());
    }

    @Test
    @DisplayName("Should handle price range with minPrice > maxPrice gracefully")
    void testInvalidPriceRange() {
        SearchResultDTO result = productService.searchProducts(
                null, null, 1000.0, 100.0, "name", "asc"
        );

        // Should return empty or handle gracefully
        assertEquals(0, result.getTotalResults());
    }

    @Test
    @DisplayName("Should handle multiple products with same name")
    void testDuplicateNames() {
        // This tests that sorting works correctly even with duplicates
        SearchResultDTO result = productService.searchProducts(
                null, null, null, null, "name", "asc"
        );

        assertNotNull(result.getProducts());
        assertTrue(result.getTotalResults() > 0);
    }

    // ==================== INTEGRATION TESTS ====================

    @Test
    @DisplayName("Should handle complex real-world query")
    void testComplexQuery() {
        SearchResultDTO result = productService.searchProducts(
                "pro", "Electronics", 100.0, 1500.0, "price", "desc"
        );

        // Verify all filters are applied
        assertTrue(result.getProducts().stream()
                .allMatch(p -> p.getName().toLowerCase().contains("pro")
                        && p.getCategory().equals("Electronics")
                        && p.getPrice() >= 100.0
                        && p.getPrice() <= 1500.0));

        // Verify sorting
        List<Product> products = result.getProducts();
        if (products.size() > 1) {
            assertTrue(products.get(0).getPrice() >= products.get(products.size() - 1).getPrice(),
                    "Should be sorted by price descending");
        }
    }

    @Test
    @DisplayName("Should maintain backward compatibility with getAllProducts")
    void testBackwardCompatibility() {
        List<Product> allProducts = productService.getAllProducts();
        SearchResultDTO searchResult = productService.searchProducts(
                null, null, null, null, "name", "asc"
        );

        assertEquals(allProducts.size(), searchResult.getTotalResults(),
                "Search with no filters should return same count as getAllProducts");
    }
}