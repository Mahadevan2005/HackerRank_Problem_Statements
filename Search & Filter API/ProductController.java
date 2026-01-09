package com.example.productsearch.controller;

import com.example.productsearch.dto.SearchResultDTO;
import com.example.productsearch.entity.Product;
import com.example.productsearch.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    /**
     * Original endpoint - returns all products.
     * DO NOT MODIFY - maintains backward compatibility.
     */
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    /**
     * TODO: Implement search endpoint with filtering and sorting.
     * 
     * Endpoint: GET /api/products/search
     * 
     * Query parameters (all optional):
     * - search: String (product name search term)
     * - category: String (exact category match)
     * - minPrice: Double (minimum price, inclusive)
     * - maxPrice: Double (maximum price, inclusive)
     * - sortBy: String (field to sort by: "name" or "price", default: "name")
     * - sortDirection: String (direction: "asc" or "desc", default: "asc")
     * 
     * @return SearchResultDTO containing filtered products and metadata
     */
    @GetMapping("/search")
    public ResponseEntity<SearchResultDTO> searchProducts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {
        
        // TODO: Call productService.searchProducts with all parameters
        // Return the SearchResultDTO wrapped in ResponseEntity.ok()
        
        throw new UnsupportedOperationException("Search endpoint not implemented yet");
    }
}