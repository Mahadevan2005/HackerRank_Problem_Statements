package com.example.productsearch.service;

import com.example.productsearch.dto.SearchResultDTO;
import com.example.productsearch.entity.Product;
import com.example.productsearch.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    /**
     * Returns all products (original functionality - DO NOT MODIFY)
     */
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    /**
     * TODO: Implement search and filter functionality.
     * 
     * This method should:
     * 1. Handle null/empty parameters by treating them as "no filter"
     * 2. Apply all filters using repository methods
     * 3. Sort results based on sortBy and sortDirection
     * 4. Build and return SearchResultDTO with:
     *    - Filtered and sorted products
     *    - Total count
     *    - Applied filters metadata
     * 
     * @param search Search term for product name (optional)
     * @param category Category filter (optional)
     * @param minPrice Minimum price (optional, default: 0)
     * @param maxPrice Maximum price (optional, default: no limit)
     * @param sortBy Field to sort by: "name" or "price" (default: "name")
     * @param sortDirection Sort direction: "asc" or "desc" (default: "asc")
     * @return SearchResultDTO containing filtered products and metadata
     */
    public SearchResultDTO searchProducts(
            String search,
            String category,
            Double minPrice,
            Double maxPrice,
            String sortBy,
            String sortDirection) {
        
        // TODO: Step 1 - Handle default values
        // If minPrice is null, set it to 0.0
        // If maxPrice is null, set it to Double.MAX_VALUE
        // If search is empty string, treat as null
        // Validate and default sortBy and sortDirection
        
        // TODO: Step 2 - Fetch filtered products from repository
        // Use the custom query method you created in ProductRepository
        
        // TODO: Step 3 - Sort the results
        // Create a Comparator based on sortBy and sortDirection
        // Sort the list using the comparator
        
        // TODO: Step 4 - Build applied filters map
        // Create a map containing all the filter values that were used
        
        // TODO: Step 5 - Create and return SearchResultDTO
        // Include: products, totalResults, appliedFilters
        
        throw new UnsupportedOperationException("Search functionality not implemented yet");
    }

    /**
     * TODO: Helper method to create comparator based on sort parameters.
     * 
     * @param sortBy Field to sort by
     * @param sortDirection Direction to sort
     * @return Comparator for Product
     */
    private Comparator<Product> createComparator(String sortBy, String sortDirection) {
        // TODO: Implement comparator logic
        // If sortBy is "price", compare by price
        // If sortBy is "name", compare by name
        // Default to name if invalid sortBy
        // Reverse comparator if sortDirection is "desc"
        
        throw new UnsupportedOperationException("Comparator creation not implemented yet");
    }
}