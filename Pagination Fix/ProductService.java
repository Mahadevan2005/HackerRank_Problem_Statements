package com.example.pagination.service;

import com.example.pagination.dto.PageResponse;
import com.example.pagination.entity.Product;
import com.example.pagination.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    /**
     * Retrieves paginated products with sorting.
     * 
     * BUGS PRESENT:
     * - Incorrect offset calculation
     * - Edge cases not handled properly
     * - Sorting logic has issues
     * - Metadata calculations are wrong
     * 
     * YOUR TASK: Fix all the bugs while keeping the method signature unchanged.
     */
    public PageResponse getProducts(int page, int size, String sortBy, String sortDirection) {
        
        // BUG: Offset calculation is incorrect
        int offset = page + size; // WRONG! Should be page * size
        
        // Get all products from database
        List<Product> allProducts = productRepository.findAll();
        long totalElements = allProducts.size();
        
        // BUG: Not validating or normalizing input parameters
        // Should handle negative page, invalid size, etc.
        
        // BUG: Sort field validation missing
        // Should default to "name" if invalid field provided
        Comparator<Product> comparator;
        if (sortBy.equals("price")) {
            comparator = Comparator.comparing(Product::getPrice);
        } else if (sortBy.equals("category")) {
            comparator = Comparator.comparing(Product::getCategory);
        } else {
            comparator = Comparator.comparing(Product::getName);
        }
        
        // BUG: Sort direction not being applied correctly
        // Currently always sorts ascending regardless of sortDirection parameter
        if (sortDirection.equals("desc")) {
            // Not actually reversing!
        }
        
        List<Product> sortedProducts = allProducts.stream()
                .sorted(comparator)
                .collect(Collectors.toList());
        
        // BUG: Not handling case where offset is beyond list size
        // This will throw IndexOutOfBoundsException
        List<Product> pageContent = sortedProducts.subList(
                offset, 
                Math.min(offset + size, sortedProducts.size())
        );
        
        // BUG: Total pages calculation is wrong
        int totalPages = (int) totalElements / size; // Missing ceiling!
        
        // BUG: hasNext and hasPrevious logic is incorrect
        boolean hasNext = page < totalPages; // Off by one!
        boolean hasPrevious = page > 1; // Should be page > 0
        
        return new PageResponse(
                pageContent,
                totalElements,
                totalPages,
                page,
                size,
                hasNext,
                hasPrevious
        );
    }
}