package com.example.productsearch.repository;

import com.example.productsearch.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    // TODO: Add query method for searching by name (case-insensitive)
    // Hint: Use Spring Data JPA naming convention: findByNameContainingIgnoreCase
    
    // TODO: Add query method for filtering by category
    // Hint: findByCategory
    
    // TODO: Add query method for filtering by price range
    // Hint: findByPriceBetween
    
    // TODO: Add custom query that combines all filters
    // Use @Query annotation with JPQL
    // Example:
    // @Query("SELECT p FROM Product p WHERE ...")
    // List<Product> searchProducts(@Param("search") String search, ...);
    
}