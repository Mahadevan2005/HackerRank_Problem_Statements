# Java SpringBoot: Configuration Cache Optimization

In this project, there is a high-traffic microservice processing thousands of requests per second. The service uses a `ConfigurationService` to retrieve application settings from a database. Performance monitoring shows repeated database lookups for the same configuration keys are causing significant performance degradation. A caching mechanism is needed to optimize lookups while maintaining data freshness.

Here is an example of a configuration lookup:
```java
String taxRate = configService.getConfig("tax_rate");
// Without cache: ~100ms (database query)
// With cache: ~1ms (memory lookup)
```

Here is an example of the cache behavior:
```java
// First lookup: Cache miss, query database
getConfig("tax_rate") → "0.15" (~100ms)

// Second lookup within TTL: Cache hit
getConfig("tax_rate") → "0.15" (~1ms)

// After TTL expires: Cache miss, refresh
getConfig("tax_rate") → "0.15" (~100ms)
```

The application should adhere to the following implementation requirements:

**Implement caching in ConfigurationService:**
- Method `getConfig(String key)` must return cached value if available and fresh (within TTL), otherwise fetch from database and cache with timestamp
- Method `invalidateCache(String key)` must remove specific key from cache when configuration is updated
- Method `clearCache()` must clear entire cache for manual refresh
- Use `ConcurrentHashMap` for thread-safe cache storage
- Store both value and timestamp for each cache entry
- Do not use Spring Cache annotations (@Cacheable, @CacheEvict) or external libraries (Redis, Caffeine, Guava)

**Cache Configuration (provided in application.yml):**
- `ttl-seconds: 60` - Cache entries expire after 60 seconds
- `max-size: 1000` - Maximum number of cached entries
- `cleanup-interval: 300` - Cleanup stale entries every 300 seconds

**Caching Behavior:**

**Cache Hit (within TTL):**
- Return cached value immediately without database query
- Target response time: <2ms

**Cache Miss or Expired:**
- Query database (simulated delay: ~50-100ms)
- Store result in cache with current timestamp
- Return value

**Cache Invalidation:**
- When `updateConfig(key, value)` is called, invalidate that specific key
- Next lookup fetches fresh value from database

**Thread Safety Requirements:**
- Handle concurrent access from 100+ threads
- Avoid race conditions where multiple threads query database for same key simultaneously
- Use `ConcurrentHashMap.computeIfAbsent()` or proper synchronization

**Cache Expiration Logic:**
```
ageInMillis = System.currentTimeMillis() - cachedEntry.timestamp
ageInSeconds = ageInMillis / 1000

if (ageInSeconds > ttlSeconds) {
    // Expired: fetch from database, update cache
} else {
    // Fresh: return cached value
}
```

**Memory Management:**
- When cache reaches max-size, evict oldest entries before adding new ones
- Implement periodic cleanup of expired entries
- Consider LRU (Least Recently Used) eviction strategy

**Performance Goals:**
- Cached lookups: 50x+ faster than database queries (<2ms vs ~100ms)
- No race conditions under concurrent load
- Memory usage respects max-size limit
- Fresh data returned within TTL window

**Implementation Constraints:**
- Modify only `ConfigurationService.java` to implement caching logic
- Create internal classes (e.g., `CachedEntry`) if needed to store value + timestamp
- Use standard Java collections and concurrency utilities
- Do not modify controller, entity, repository, or test files
- Handle null values and missing keys gracefully

**Example Scenarios:**

Scenario 1 - First lookup (cold cache): `getConfig("tax_rate")` queries database, caches "0.15", returns in ~100ms

Scenario 2 - Repeated lookup (warm cache): `getConfig("tax_rate")` returns cached "0.15" in ~1ms

Scenario 3 - After 65 seconds (expired): `getConfig("tax_rate")` re-queries database, updates cache, returns in ~100ms

Scenario 4 - After update: `updateConfig("tax_rate", "0.18")` invalidates cache, next `getConfig("tax_rate")` fetches "0.18" from database

---

## Project Folder Structure
```
config-optimization-service/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── example/
│   │   │           └── config/
│   │   │               ├── ConfigOptimizationApplication.java
│   │   │               ├── config/
│   │   │               │   └── CacheProperties.java
│   │   │               ├── controller/
│   │   │               │   └── OrderController.java
│   │   │               ├── entity/
│   │   │               │   └── Configuration.java
│   │   │               ├── repository/
│   │   │               │   └── ConfigurationRepository.java
│   │   │               └── service/
│   │   │                   └── ConfigurationService.java
│   │   └── resources/
│   │       ├── application.yml
│   │       └── data.sql
│   └── test/
│       └── java/
│           └── com/
│               └── example/
│                   └── config/
│                       └── service/
│                           └── ConfigurationServiceTest.java
└── README.md