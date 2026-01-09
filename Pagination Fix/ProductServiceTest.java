package com.example.pagination.service;

import com.example.pagination.dto.PageResponse;
import com.example.pagination.entity.Product;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ProductServiceTest {

    @Autowired
    private ProductService productService;

    @Test
    @DisplayName("Should return first page with correct items")
    void testFirstPage() {
        PageResponse response = productService.getProducts(0, 10, "name", "asc");
        
        assertEquals(10, response.getContent().size(), "First page should have 10 items");
        assertEquals(25, response.getTotalElements(), "Total elements should be 25");
        assertEquals(3, response.getTotalPages(), "Total pages should be 3 (25/10 = 3)");
        assertEquals(0, response.getCurrentPage(), "Current page should be 0");
        assertTrue(response.isHasNext(), "Should have next page");
        assertFalse(response.isHasPrevious(), "Should not have previous page");
    }

    @Test
    @DisplayName("Should return second page with correct items")
    void testSecondPage() {
        PageResponse response = productService.getProducts(1, 10, "name", "asc");
        
        assertEquals(10, response.getContent().size(), "Second page should have 10 items");
        assertEquals(25, response.getTotalElements());
        assertEquals(1, response.getCurrentPage(), "Current page should be 1");
        assertTrue(response.isHasNext(), "Should have next page");
        assertTrue(response.isHasPrevious(), "Should have previous page");
    }

    @Test
    @DisplayName("Should return last page with remaining items")
    void testLastPage() {
        PageResponse response = productService.getProducts(2, 10, "name", "asc");
        
        assertEquals(5, response.getContent().size(), "Last page should have 5 items");
        assertEquals(25, response.getTotalElements());
        assertEquals(2, response.getCurrentPage(), "Current page should be 2");
        assertFalse(response.isHasNext(), "Should not have next page");
        assertTrue(response.isHasPrevious(), "Should have previous page");
    }

    @Test
    @DisplayName("Should return empty list when page is beyond available data")
    void testPageBeyondData() {
        PageResponse response = productService.getProducts(10, 10, "name", "asc");
        
        assertTrue(response.getContent().isEmpty(), "Should return empty list");
        assertEquals(25, response.getTotalElements(), "Total elements should still be 25");
        assertEquals(3, response.getTotalPages());
        assertFalse(response.isHasNext(), "Should not have next page");
        assertTrue(response.isHasPrevious(), "Should have previous page");
    }

    @Test
    @DisplayName("Should handle page size larger than total items")
    void testPageSizeLargerThanTotal() {
        PageResponse response = productService.getProducts(0, 100, "name", "asc");
        
        assertEquals(25, response.getContent().size(), "Should return all 25 items");
        assertEquals(25, response.getTotalElements());
        assertEquals(1, response.getTotalPages(), "Should be 1 page total");
        assertFalse(response.isHasNext(), "Should not have next page");
        assertFalse(response.isHasPrevious(), "Should not have previous page");
    }

    @Test
    @DisplayName("Should sort by price in ascending order")
    void testSortByPriceAscending() {
        PageResponse response = productService.getProducts(0, 5, "price", "asc");
        
        assertEquals(5, response.getContent().size());
        
        // Verify ascending order
        for (int i = 0; i < response.getContent().size() - 1; i++) {
            Product current = response.getContent().get(i);
            Product next = response.getContent().get(i + 1);
            assertTrue(current.getPrice() <= next.getPrice(), 
                    "Products should be sorted by price ascending");
        }
        
        // First item should be the cheapest
        assertEquals(19.99, response.getContent().get(0).getPrice(), 
                "First item should have lowest price");
    }

    @Test
    @DisplayName("Should sort by price in descending order")
    void testSortByPriceDescending() {
        PageResponse response = productService.getProducts(0, 5, "price", "desc");
        
        assertEquals(5, response.getContent().size());
        
        // Verify descending order
        for (int i = 0; i < response.getContent().size() - 1; i++) {
            Product current = response.getContent().get(i);
            Product next = response.getContent().get(i + 1);
            assertTrue(current.getPrice() >= next.getPrice(), 
                    "Products should be sorted by price descending");
        }
        
        // First item should be the most expensive
        assertEquals(1299.99, response.getContent().get(0).getPrice(), 
                "First item should have highest price");
    }

    @Test
    @DisplayName("Should sort by category")
    void testSortByCategory() {
        PageResponse response = productService.getProducts(0, 10, "category", "asc");
        
        assertEquals(10, response.getContent().size());
        
        // Verify categories are in alphabetical order
        for (int i = 0; i < response.getContent().size() - 1; i++) {
            Product current = response.getContent().get(i);
            Product next = response.getContent().get(i + 1);
            assertTrue(current.getCategory().compareTo(next.getCategory()) <= 0,
                    "Products should be sorted by category ascending");
        }
    }

    @Test
    @DisplayName("Should default to sorting by name if invalid field provided")
    void testInvalidSortField() {
        PageResponse response1 = productService.getProducts(0, 5, "invalidField", "asc");
        PageResponse response2 = productService.getProducts(0, 5, "name", "asc");
        
        // Should produce same results
        assertEquals(response2.getContent().get(0).getName(), 
                response1.getContent().get(0).getName(),
                "Invalid sort field should default to name");
    }

    @Test
    @DisplayName("Should handle case-insensitive sort direction")
    void testCaseInsensitiveSortDirection() {
        PageResponse response1 = productService.getProducts(0, 5, "price", "DESC");
        PageResponse response2 = productService.getProducts(0, 5, "price", "desc");
        
        assertEquals(response1.getContent().get(0).getPrice(), 
                response2.getContent().get(0).getPrice(),
                "Sort direction should be case-insensitive");
    }

    @Test
    @DisplayName("Should handle negative page number as page 0")
    void testNegativePageNumber() {
        PageResponse response = productService.getProducts(-1, 10, "name", "asc");
        
        assertEquals(10, response.getContent().size());
        assertEquals(0, response.getCurrentPage(), "Negative page should be treated as page 0");
        assertFalse(response.isHasPrevious(), "Page 0 should not have previous");
    }

    @Test
    @DisplayName("Should handle zero page size by using default size")
    void testZeroPageSize() {
        PageResponse response = productService.getProducts(0, 0, "name", "asc");
        
        assertEquals(10, response.getContent().size(), "Zero size should default to 10");
        assertEquals(10, response.getPageSize(), "Page size should be 10");
    }

    @Test
    @DisplayName("Should handle negative page size by using default size")
    void testNegativePageSize() {
        PageResponse response = productService.getProducts(0, -5, "name", "asc");
        
        assertEquals(10, response.getContent().size(), "Negative size should default to 10");
        assertEquals(10, response.getPageSize(), "Page size should be 10");
    }

    @Test
    @DisplayName("Should calculate total pages correctly with exact division")
    void testTotalPagesExactDivision() {
        PageResponse response = productService.getProducts(0, 5, "name", "asc");
        
        assertEquals(5, response.getTotalPages(), "25 items / 5 per page = 5 pages");
    }

    @Test
    @DisplayName("Should calculate total pages correctly with remainder")
    void testTotalPagesWithRemainder() {
        PageResponse response = productService.getProducts(0, 7, "name", "asc");
        
        assertEquals(4, response.getTotalPages(), "25 items / 7 per page = 4 pages (ceiling)");
    }

    @Test
    @DisplayName("Should maintain consistent results across pages")
    void testConsistentPagination() {
        PageResponse page0 = productService.getProducts(0, 10, "name", "asc");
        PageResponse page1 = productService.getProducts(1, 10, "name", "asc");
        PageResponse page2 = productService.getProducts(2, 10, "name", "asc");
        
        // Verify no overlapping items
        String lastItemPage0 = page0.getContent().get(9).getName();
        String firstItemPage1 = page1.getContent().get(0).getName();
        
        assertNotEquals(lastItemPage0, firstItemPage1, 
                "Last item of page 0 should not equal first item of page 1");
        
        // Verify all items are accounted for
        int totalItems = page0.getContent().size() + 
                        page1.getContent().size() + 
                        page2.getContent().size();
        assertEquals(25, totalItems, "All pages should account for all 25 items");
    }

    @Test
    @DisplayName("Should handle single item page size")
    void testSingleItemPageSize() {
        PageResponse response = productService.getProducts(0, 1, "name", "asc");
        
        assertEquals(1, response.getContent().size());
        assertEquals(25, response.getTotalPages(), "Should have 25 pages with size 1");
        assertTrue(response.isHasNext());
        assertFalse(response.isHasPrevious());
    }

    @Test
    @DisplayName("Should correctly identify middle page with hasNext and hasPrevious")
    void testMiddlePageFlags() {
        PageResponse response = productService.getProducts(1, 10, "name", "asc");
        
        assertTrue(response.isHasNext(), "Middle page should have next");
        assertTrue(response.isHasPrevious(), "Middle page should have previous");
    }
}