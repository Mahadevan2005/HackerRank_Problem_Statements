package com.example.config.service;

import com.example.config.config.CacheProperties;
import com.example.config.entity.Configuration;
import com.example.config.repository.ConfigurationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ConfigurationService {

    @Autowired
    private ConfigurationRepository repository;

    @Autowired
    private CacheProperties cacheProperties;

    // TODO: Implement cache storage
    // Hint: Use ConcurrentHashMap for thread safety
    // You'll need to store both the value and timestamp for each entry
    private final ConcurrentHashMap<String, CachedEntry> cache = new ConcurrentHashMap<>();

    /**
     * Inner class to represent a cached entry with value and timestamp.
     * TODO: Complete this class implementation
     */
    private static class CachedEntry {
        private final String value;
        private final long timestamp;

        public CachedEntry(String value, long timestamp) {
            this.value = value;
            this.timestamp = timestamp;
        }

        public String getValue() {
            return value;
        }

        public long getTimestamp() {
            return timestamp;
        }

        public boolean isExpired(long ttlMillis) {
            long currentTime = System.currentTimeMillis();
            long age = currentTime - timestamp;
            return age > ttlMillis;
        }
    }

    /**
     * Retrieves configuration value for the given key.
     * Should use cache if available and fresh, otherwise fetch from database.
     * 
     * Performance requirements:
     * - Cache hit: <2ms
     * - Cache miss: ~100ms (database lookup)
     * - Thread-safe for concurrent access
     * 
     * @param key The configuration key
     * @return The configuration value, or null if not found
     */
    public String getConfig(String key) {
        // TODO: Implement caching logic
        // 
        // Steps:
        // 1. Check if key exists in cache
        // 2. If cached and not expired, return cached value
        // 3. If not cached or expired, fetch from database
        // 4. Store fetched value in cache with current timestamp
        // 5. Return the value
        // 
        // Thread safety considerations:
        // - Use ConcurrentHashMap.computeIfAbsent() to avoid race conditions
        // - Or use synchronized blocks on specific keys
        
        // Current implementation: No caching, always queries database (SLOW!)
        return fetchFromDatabase(key);
    }

    /**
     * Fetches configuration from database with simulated delay.
     * This method simulates real-world database latency.
     * DO NOT MODIFY THIS METHOD.
     */
    private String fetchFromDatabase(String key) {
        // Simulate database latency (50-100ms)
        try {
            Thread.sleep(50 + (long)(Math.random() * 50));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        Optional<Configuration> config = repository.findByKey(key);
        return config.map(Configuration::getValue).orElse(null);
    }

    /**
     * Updates a configuration value in the database.
     * Should invalidate the cache for this key.
     * 
     * @param key The configuration key
     * @param value The new value
     */
    public void updateConfig(String key, String value) {
        Configuration config = repository.findByKey(key)
                .orElse(new Configuration(key, value));
        
        config.setValue(value);
        config.setUpdatedAt(LocalDateTime.now());
        repository.save(config);

        // TODO: Invalidate cache for this key
        // After updating database, the cached value is stale
    }

    /**
     * Invalidates (removes) a specific key from the cache.
     * Used when configuration is updated.
     * 
     * @param key The configuration key to invalidate
     */
    public void invalidateCache(String key) {
        // TODO: Remove the key from cache
        throw new UnsupportedOperationException("Cache invalidation not implemented yet");
    }

    /**
     * Clears the entire cache.
     * Used for manual cache refresh or testing.
     */
    public void clearCache() {
        // TODO: Clear all entries from cache
        throw new UnsupportedOperationException("Cache clear not implemented yet");
    }

    /**
     * Removes expired entries from cache.
     * Should be called periodically to prevent memory leaks.
     * 
     * This method can be called manually in tests or scheduled with @Scheduled.
     */
    public void cleanupExpiredEntries() {
        // TODO: Remove all expired entries from cache
        // Iterate through cache and remove entries where:
        // (currentTime - entry.timestamp) > (ttlSeconds * 1000)
        
        throw new UnsupportedOperationException("Cache cleanup not implemented yet");
    }

    /**
     * Returns the current size of the cache.
     * Used for monitoring and testing.
     * 
     * @return Number of entries in cache
     */
    public int getCacheSize() {
        // TODO: Return cache.size()
        return 0;
    }

    /**
     * Checks if cache size exceeds max-size limit and evicts oldest entries.
     * Should be called after adding new entries.
     */
    private void enforceMaxSize() {
        // TODO: If cache size exceeds maxSize, remove oldest entries
        // Strategy: Remove entries with oldest timestamps until size <= maxSize
        
        // Optional: Implement LRU (Least Recently Used) eviction
    }
}