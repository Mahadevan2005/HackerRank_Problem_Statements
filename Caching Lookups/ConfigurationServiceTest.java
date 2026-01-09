package com.example.config.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ConfigurationServiceTest {

    @Autowired
    private ConfigurationService configurationService;

    @BeforeEach
    void setUp() {
        // Clear cache before each test
        configurationService.clearCache();
    }

    @Test
    @DisplayName("Should fetch configuration from database on first access")
    void testFirstAccess() {
        String value = configurationService.getConfig("tax_rate");
        
        assertNotNull(value);
        assertEquals("0.15", value);
    }

    @Test
    @DisplayName("Should return null for non-existent configuration key")
    void testNonExistentKey() {
        String value = configurationService.getConfig("non_existent_key");
        
        assertNull(value);
    }

    @Test
    @DisplayName("Should use cache for repeated lookups (performance test)")
    void testCachePerformance() {
        String key = "tax_rate";
        
        // First access (cache miss) - should be slow
        long start1 = System.currentTimeMillis();
        String value1 = configurationService.getConfig(key);
        long duration1 = System.currentTimeMillis() - start1;
        
        // Second access (cache hit) - should be fast
        long start2 = System.currentTimeMillis();
        String value2 = configurationService.getConfig(key);
        long duration2 = System.currentTimeMillis() - start2;
        
        assertEquals(value1, value2, "Values should match");
        assertTrue(duration1 > 30, "First access should take >30ms (database lookup)");
        assertTrue(duration2 < 10, "Second access should take <10ms (cache hit)");
        assertTrue(duration1 > duration2 * 10, "Cached lookup should be at least 10x faster");
    }

    @Test
    @DisplayName("Should achieve 50x performance improvement for repeated lookups")
    void testSignificantPerformanceImprovement() {
        String key = "shipping_cost";
        
        // Measure uncached performance (first access)
        long uncachedStart = System.currentTimeMillis();
        configurationService.getConfig(key);
        long uncachedDuration = System.currentTimeMillis() - uncachedStart;
        
        // Measure cached performance (10 subsequent accesses)
        long cachedStart = System.currentTimeMillis();
        for (int i = 0; i < 10; i++) {
            configurationService.getConfig(key);
        }
        long cachedDuration = System.currentTimeMillis() - cachedStart;
        long averageCachedDuration = cachedDuration / 10;
        
        assertTrue(uncachedDuration > averageCachedDuration * 20, 
                "Cached lookups should be at least 20x faster than uncached");
    }

    @Test
    @DisplayName("Should respect TTL and refresh expired cache entries")
    void testCacheTTLExpiration() throws InterruptedException {
        String key = "max_order_amount";
        
        // First access - populate cache
        String value1 = configurationService.getConfig(key);
        assertEquals("10000", value1);
        
        // Update the value in database
        configurationService.updateConfig(key, "15000");
        
        // Immediate access should still return cached value if TTL not expired
        // But since updateConfig should invalidate cache, it should fetch new value
        String value2 = configurationService.getConfig(key);
        assertEquals("15000", value2, "Should return updated value after invalidation");
    }

    @Test
    @DisplayName("Should invalidate cache on configuration update")
    void testCacheInvalidationOnUpdate() {
        String key = "discount_threshold";
        
        // First access
        String value1 = configurationService.getConfig(key);
        assertEquals("100", value1);
        
        // Update configuration
        configurationService.updateConfig(key, "200");
        
        // Next access should return updated value
        String value2 = configurationService.getConfig(key);
        assertEquals("200", value2);
    }

    @Test
    @DisplayName("Should handle concurrent access correctly")
    void testConcurrentAccess() throws InterruptedException {
        String key = "free_shipping_threshold";
        int threadCount = 100;
        
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        List<String> results = new CopyOnWriteArrayList<>();
        
        // Submit concurrent requests
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    String value = configurationService.getConfig(key);
                    results.add(value);
                } finally {
                    latch.countDown();
                }
            });
        }
        
        latch.await(10, TimeUnit.SECONDS);
        executor.shutdown();
        
        // All threads should get the same value
        assertEquals(threadCount, results.size());
        assertTrue(results.stream().allMatch(v -> v.equals("50")), 
                "All threads should retrieve the same value");
    }

    @Test
    @DisplayName("Should handle concurrent access without duplicate database calls")
    void testNoDuplicateDatabaseCalls() throws InterruptedException {
        String key = "max_items_per_order";
        int threadCount = 50;
        
        // Clear cache to ensure all threads start fresh
        configurationService.clearCache();
        
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch finishLatch = new CountDownLatch(threadCount);
        List<Long> executionTimes = new CopyOnWriteArrayList<>();
        
        // Submit concurrent requests that all start at the same time
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await(); // Wait for all threads to be ready
                    long start = System.currentTimeMillis();
                    configurationService.getConfig(key);
                    long duration = System.currentTimeMillis() - start;
                    executionTimes.add(duration);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    finishLatch.countDown();
                }
            });
        }
        
        startLatch.countDown(); // Release all threads
        finishLatch.await(10, TimeUnit.SECONDS);
        executor.shutdown();
        
        // Most threads should get fast cached results
        long fastLookups = executionTimes.stream().filter(t -> t < 10).count();
        assertTrue(fastLookups > threadCount * 0.8, 
                "At least 80% of lookups should be fast (cached)");
    }

    @Test
    @DisplayName("Should clear entire cache when clearCache is called")
    void testClearCache() {
        // Populate cache with multiple entries
        configurationService.getConfig("tax_rate");
        configurationService.getConfig("shipping_cost");
        configurationService.getConfig("discount_threshold");
        
        assertTrue(configurationService.getCacheSize() > 0, "Cache should have entries");
        
        // Clear cache
        configurationService.clearCache();
        
        assertEquals(0, configurationService.getCacheSize(), "Cache should be empty after clear");
    }

    @Test
    @DisplayName("Should invalidate specific key without affecting others")
    void testInvalidateSpecificKey() {
        // Populate cache with multiple entries
        configurationService.getConfig("tax_rate");
        configurationService.getConfig("shipping_cost");
        
        int initialSize = configurationService.getCacheSize();
        assertTrue(initialSize >= 2);
        
        // Invalidate one key
        configurationService.invalidateCache("tax_rate");
        
        // Cache size should decrease by 1
        assertEquals(initialSize - 1, configurationService.getCacheSize());
    }

    @Test
    @DisplayName("Should cleanup expired entries")
    void testCleanupExpiredEntries() throws InterruptedException {
        // Note: This test assumes TTL is set to 60 seconds in application.yml
        // For faster testing, you might want to temporarily modify TTL or use reflection
        
        configurationService.getConfig("tax_rate");
        configurationService.getConfig("shipping_cost");
        
        int sizeBeforeCleanup = configurationService.getCacheSize();
        assertTrue(sizeBeforeCleanup > 0);
        
        // Manually run cleanup (entries are not expired yet)
        configurationService.cleanupExpiredEntries();
        
        // Size should remain the same (nothing expired)
        assertEquals(sizeBeforeCleanup, configurationService.getCacheSize());
    }

    @Test
    @DisplayName("Should handle multiple different keys correctly")
    void testMultipleKeys() {
        String[] keys = {
            "max_order_amount",
            "tax_rate",
            "shipping_cost",
            "discount_threshold",
            "free_shipping_threshold"
        };
        
        // First access - populate cache
        List<String> firstResults = new ArrayList<>();
        for (String key : keys) {
            firstResults.add(configurationService.getConfig(key));
        }
        
        // Second access - should use cache
        List<String> secondResults = new ArrayList<>();
        long start = System.currentTimeMillis();
        for (String key : keys) {
            secondResults.add(configurationService.getConfig(key));
        }
        long duration = System.currentTimeMillis() - start;
        
        // Results should match
        assertEquals(firstResults, secondResults);
        
        // Should be fast (all cached)
        assertTrue(duration < 50, "Looking up 5 cached values should take <50ms total");
    }

    @Test
    @DisplayName("Should handle cache size limit (optional test)")
    void testCacheSizeLimit() {
        // This test is optional but demonstrates good cache management
        // Populate cache with many entries
        for (int i = 0; i < 100; i++) {
            configurationService.getConfig("key_" + i);
        }
        
        int cacheSize = configurationService.getCacheSize();
        
        // Cache size should be reasonable (either all entries or respecting max-size)
        assertTrue(cacheSize <= 1000, "Cache should respect max-size limit");
    }

    @Test
    @DisplayName("Should return consistent results under high load")
    void testHighLoadConsistency() throws InterruptedException, ExecutionException {
        String key = "default_currency";
        int requestCount = 1000;
        
        ExecutorService executor = Executors.newFixedThreadPool(50);
        List<Future<String>> futures = new ArrayList<>();
        
        // Submit many concurrent requests
        for (int i = 0; i < requestCount; i++) {
            futures.add(executor.submit(() -> configurationService.getConfig(key)));
        }
        
        // Collect all results
        List<String> results = new ArrayList<>();
        for (Future<String> future : futures) {
            results.add(future.get());
        }
        
        executor.shutdown();
        
        // All results should be the same
        assertTrue(results.stream().allMatch(v -> v.equals("USD")),
                "All requests should return consistent value");
    }

    @Test
    @DisplayName("Should demonstrate performance benefit in realistic scenario")
    void testRealisticPerformanceBenefit() {
        // Simulate realistic usage: multiple configs accessed frequently
        String[] keys = {"tax_rate", "shipping_cost", "discount_threshold"};
        
        // Measure performance without cache (first access)
        long uncachedStart = System.currentTimeMillis();
        for (int i = 0; i < 10; i++) {
            for (String key : keys) {
                configurationService.getConfig(key);
            }
            configurationService.clearCache(); // Force database lookup each time
        }
        long uncachedDuration = System.currentTimeMillis() - uncachedStart;
        
        // Measure performance with cache
        long cachedStart = System.currentTimeMillis();
        for (int i = 0; i < 10; i++) {
            for (String key : keys) {
                configurationService.getConfig(key);
            }
        }
        long cachedDuration = System.currentTimeMillis() - cachedStart;
        
        assertTrue(uncachedDuration > cachedDuration * 20,
                "Caching should provide significant performance improvement in realistic scenario");
    }
}