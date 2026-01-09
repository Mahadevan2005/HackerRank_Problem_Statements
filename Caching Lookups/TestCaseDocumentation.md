# Test Case Specification
## Configuration Cache Optimization

---

## Coverage Matrix

| ID | Title | Type | Priority | Focus |
|----|-------|------|----------|-------|
| TC-01 | First Lookup (Cache Miss) | Functional | P0 | Cold cache |
| TC-02 | Repeated Lookup (Cache Hit) | Performance | P0 | Warm cache |
| TC-03 | Cache Expiration After TTL | Functional | P0 | TTL enforcement |
| TC-04 | Cache Invalidation on Update | Functional | P0 | Invalidation |
| TC-05 | Clear Entire Cache | Functional | P1 | Manual refresh |
| TC-06 | Concurrent Cache Access | Concurrency | P0 | Thread safety |
| TC-07 | Duplicate Query Prevention | Concurrency | P0 | Race conditions |
| TC-08 | Performance Improvement | Performance | P0 | Speed test |
| TC-09 | Cache Size Limit Enforcement | Memory | P1 | Max size |
| TC-10 | Expired Entry Cleanup | Memory | P1 | Memory management |
| TC-11 | Null Value Handling | Edge Case | P1 | Missing keys |
| TC-12 | Empty Key Handling | Edge Case | P1 | Invalid input |
| TC-13 | Multiple Keys Caching | Functional | P0 | Multiple entries |
| TC-14 | Partial Cache Invalidation | Functional | P1 | Selective invalidation |
| TC-15 | Cache Warmup Scenario | Performance | P1 | Initial load |

**Coverage:** 15 test cases | Functional: 6 | Performance: 3 | Concurrency: 2 | Memory: 2 | Edge Case: 2

---

## Test Cases

### TC-01: First Lookup (Cache Miss)
| Field | Value |
|-------|-------|
| **Type** | Functional |
| **Purpose** | Verify first lookup queries database and caches result |
| **Setup** | Empty cache, database contains `tax_rate: "0.15"` |
| **Input** | `getConfig("tax_rate")` |
| **Expected** | Returns "0.15", response time ~50-100ms (database query), value cached with timestamp |
| **Validates** | Cache miss handling, database query, value storage |

---

### TC-02: Repeated Lookup (Cache Hit)
| Field | Value |
|-------|-------|
| **Type** | Performance |
| **Purpose** | Verify cached lookups are significantly faster |
| **Setup** | Cache contains `tax_rate: "0.15"` from previous lookup (age < TTL) |
| **Input** | `getConfig("tax_rate")` called 10 times |
| **Expected** | All return "0.15", average response time <2ms, no database queries |
| **Validates** | Cache hit performance, no redundant DB calls |

---

### TC-03: Cache Expiration After TTL
| Field | Value |
|-------|-------|
| **Type** | Functional |
| **Purpose** | Verify cache respects TTL and refreshes expired entries |
| **Setup** | Cache contains `tax_rate: "0.15"`, TTL set to 60 seconds |
| **Input** | Wait 65 seconds, then call `getConfig("tax_rate")` |
| **Expected** | Returns "0.15", response time ~50-100ms (database re-query), cache updated with new timestamp |
| **Validates** | TTL enforcement, automatic refresh |

---

### TC-04: Cache Invalidation on Update
| Field | Value |
|-------|-------|
| **Type** | Functional |
| **Purpose** | Verify cache invalidation removes specific key |
| **Setup** | Cache contains `tax_rate: "0.15"` |
| **Input** | Call `invalidateCache("tax_rate")`, then `getConfig("tax_rate")` |
| **Expected** | First call removes cache entry, second call queries database and returns fresh value |
| **Validates** | Selective invalidation, fresh data after invalidation |

---

### TC-05: Clear Entire Cache
| Field | Value |
|-------|-------|
| **Type** | Functional |
| **Purpose** | Verify clearCache removes all entries |
| **Setup** | Cache contains 5 entries: tax_rate, shipping_cost, discount_threshold, max_order_amount, currency |
| **Input** | Call `clearCache()`, then `getConfig()` for each key |
| **Expected** | All subsequent lookups query database, cache size is 0 after clear |
| **Validates** | Complete cache clearing, bulk invalidation |

---

### TC-06: Concurrent Cache Access
| Field | Value |
|-------|-------|
| **Type** | Concurrency |
| **Purpose** | Verify thread-safe access under concurrent load |
| **Setup** | Cache contains `tax_rate: "0.15"` |
| **Input** | 100 threads simultaneously call `getConfig("tax_rate")` |
| **Expected** | All threads return "0.15", no exceptions (ConcurrentModificationException, etc.), consistent results |
| **Validates** | Thread safety, concurrent reads |

---

### TC-07: Duplicate Query Prevention
| Field | Value |
|-------|-------|
| **Type** | Concurrency |
| **Purpose** | Verify multiple threads don't duplicate database queries for same key |
| **Setup** | Empty cache, database contains `shipping_cost: "5.99"` |
| **Input** | 50 threads simultaneously call `getConfig("shipping_cost")` for first time |
| **Expected** | Only 1 database query executed (not 50), all threads receive "5.99", value cached |
| **Validates** | Race condition prevention, computeIfAbsent or locking strategy |

---

### TC-08: Performance Improvement
| Field | Value |
|-------|-------|
| **Type** | Performance |
| **Purpose** | Verify 50x+ performance improvement |
| **Setup** | Measure uncached vs cached lookup times |
| **Input** | 100 lookups without cache (cold), 100 lookups with cache (warm) |
| **Expected** | Uncached average: ~100ms, Cached average: <2ms, speedup ratio > 50x |
| **Validates** | Performance target achievement |

---

### TC-09: Cache Size Limit Enforcement
| Field | Value |
|-------|-------|
| **Type** | Memory |
| **Purpose** | Verify cache respects max-size limit |
| **Setup** | max-size set to 100 |
| **Input** | Add 150 unique configuration entries to cache |
| **Expected** | Cache size never exceeds 100, oldest entries evicted when limit reached |
| **Validates** | Memory limit enforcement, eviction strategy |

---

### TC-10: Expired Entry Cleanup
| Field | Value |
|-------|-------|
| **Type** | Memory |
| **Purpose** | Verify expired entries are cleaned up periodically |
| **Setup** | Cache contains 10 entries, all older than TTL |
| **Input** | Wait for cleanup interval + trigger cleanup (manual or automatic) |
| **Expected** | All expired entries removed from cache, memory freed |
| **Validates** | Automatic cleanup, memory efficiency |

---

### TC-11: Null Value Handling
| Field | Value |
|-------|-------|
| **Type** | Edge Case |
| **Purpose** | Verify handling of missing configuration keys |
| **Setup** | Database does not contain key "nonexistent_key" |
| **Input** | `getConfig("nonexistent_key")` |
| **Expected** | Returns null (or default value), no exception thrown, null not cached (or cached with special marker) |
| **Validates** | Missing key handling, null safety |

---

### TC-12: Empty Key Handling
| Field | Value |
|-------|-------|
| **Type** | Edge Case |
| **Purpose** | Verify handling of empty or null key parameter |
| **Setup** | Cache initialized |
| **Input** | `getConfig(null)`, `getConfig("")`, `getConfig("   ")` |
| **Expected** | Returns null or throws appropriate exception, no cache corruption |
| **Validates** | Input validation, defensive programming |

---

### TC-13: Multiple Keys Caching
| Field | Value |
|-------|-------|
| **Type** | Functional |
| **Purpose** | Verify independent caching of different keys |
| **Setup** | Database contains multiple configurations |
| **Input** | `getConfig("tax_rate")`, `getConfig("shipping_cost")`, `getConfig("discount_threshold")` |
| **Expected** | Each cached independently with own timestamp, retrievals are independent |
| **Validates** | Multi-key support, isolation between entries |

---

### TC-14: Partial Cache Invalidation
| Field | Value |
|-------|-------|
| **Type** | Functional |
| **Purpose** | Verify invalidating one key doesn't affect others |
| **Setup** | Cache contains tax_rate, shipping_cost, discount_threshold |
| **Input** | `invalidateCache("tax_rate")`, then lookup all three keys |
| **Expected** | tax_rate queries database (invalidated), others return from cache (not affected) |
| **Validates** | Selective invalidation, cache isolation |

---

### TC-15: Cache Warmup Scenario
| Field | Value |
|-------|-------|
| **Type** | Performance |
| **Purpose** | Verify cache improves performance after warmup |
| **Setup** | Cold cache, 10 configuration keys in database |
| **Input** | Lookup all 10 keys once (warmup), then lookup each 10 times |
| **Expected** | First round: ~100ms each (10 DB queries), Second round: <2ms each (100 cache hits), total time reduced |
| **Validates** | Warmup benefit, repeated access performance |

---

## Cache Behavior Specification

### State Transitions

```
┌─────────────┐
│  NOT CACHED │
└──────┬──────┘
       │ getConfig(key)
       │
       ▼
┌─────────────┐    age < TTL     ┌─────────────┐
│ CACHE MISS  │ ───────────────► │  CACHED     │
│ Query DB    │                  │ (FRESH)     │
└─────────────┘                  └──────┬──────┘
       ▲                                │
       │                                │ getConfig(key)
       │                                │ return cached
       │                                │
       │ age > TTL                      │
       │                                │
       │                          ┌─────▼──────┐
       └──────────────────────────│  CACHED    │
                                  │ (EXPIRED)  │
                                  └────────────┘

invalidateCache(key) → Transition to NOT CACHED
clearCache() → All entries to NOT CACHED
```

---

## Performance Benchmarks

| Operation | Target | Measurement |
|-----------|--------|-------------|
| Database query (uncached) | ~100ms | Average of 100 queries |
| Cache hit | <2ms | Average of 100 hits |
| Speedup ratio | >50x | cached / uncached |
| Concurrent access | No degradation | 100 threads |
| Cache invalidation | <1ms | Single key removal |
| Clear cache | <10ms | Full cache clear |

---

## Cache Entry Structure

### Recommended Implementation

```java
class CachedEntry<T> {
    private final T value;
    private final long timestamp;  // System.currentTimeMillis()
    
    public boolean isExpired(long ttlMillis) {
        long age = System.currentTimeMillis() - timestamp;
        return age > ttlMillis;
    }
}
```

### Cache Storage

```java
private ConcurrentHashMap<String, CachedEntry<String>> cache;
```

---

## TTL Calculation Examples

| Cache Time | Current Time | Age | TTL | Expired? |
|------------|--------------|-----|-----|----------|
| T+0s | T+30s | 30s | 60s | No |
| T+0s | T+60s | 60s | 60s | Yes |
| T+0s | T+90s | 90s | 60s | Yes |
| T+0s | T+59s | 59s | 60s | No |

**Logic:** `(currentTimeMillis - cachedTimeMillis) / 1000 > ttlSeconds`

---

## Thread Safety Scenarios

### Scenario A: Multiple Reads (Safe)
```
Thread 1: getConfig("tax_rate") → Read from cache
Thread 2: getConfig("tax_rate") → Read from cache
Thread 3: getConfig("tax_rate") → Read from cache

Result: All succeed, concurrent reads are safe
```

### Scenario B: Simultaneous Cache Miss (Must Handle)
```
Thread 1: getConfig("new_key") → Cache miss, query DB
Thread 2: getConfig("new_key") → Cache miss, query DB?

Desired: Only ONE DB query, both threads get result
Implementation: Use computeIfAbsent or synchronized block
```

### Scenario C: Read While Invalidating (Must Handle)
```
Thread 1: getConfig("tax_rate") → Start reading
Thread 2: invalidateCache("tax_rate") → Remove entry
Thread 1: Complete reading

Result: No exceptions, consistent behavior
```

---

## Memory Management

### Eviction Strategy

When cache size reaches max-size:
1. Identify oldest entry by timestamp
2. Remove oldest entry
3. Add new entry
4. Maintain size <= max-size

### Cleanup Strategy

Periodic cleanup (every cleanup-interval seconds):
1. Iterate through all cache entries
2. Check if age > TTL
3. Remove expired entries
4. Free memory

---

## Test Execution

**Phase 1 (Core Functionality):** TC-01, TC-02, TC-03, TC-04  
**Phase 2 (Concurrency):** TC-06, TC-07  
**Phase 3 (Performance):** TC-08, TC-15  
**Phase 4 (Memory & Edge Cases):** TC-09, TC-10, TC-11, TC-12  
**Phase 5 (Advanced Features):** TC-05, TC-13, TC-14

**Pass Criteria:** Minimum 12/15 test cases must pass  
**Excellent:** All 15 test cases pass with clean implementation

---

## Scoring Rubric

| Category | Points | Criteria |
|----------|--------|----------|
| Core Caching | 30 | TC-01, TC-02, TC-03, TC-04 pass (cache hit/miss, TTL, invalidation) |
| Performance | 25 | TC-08, TC-15 pass (50x speedup achieved) |
| Thread Safety | 20 | TC-06, TC-07 pass (concurrent access, race conditions) |
| Memory Management | 15 | TC-09, TC-10 pass (size limit, cleanup) |
| Edge Cases | 10 | TC-11, TC-12, TC-13, TC-14 pass (nulls, multiple keys) |

**Total:** 100 points | **Pass:** 70+ | **Excellent:** 90+

---

## Implementation Hints

### Cache Structure
```java
private final ConcurrentHashMap<String, CachedEntry<String>> cache = new ConcurrentHashMap<>();
private final long ttlMillis;
private final int maxSize;
```

### getConfig Implementation Pattern
```java
public String getConfig(String key) {
    CachedEntry<String> entry = cache.get(key);
    
    if (entry != null && !entry.isExpired(ttlMillis)) {
        return entry.getValue();  // Cache hit
    }
    
    // Cache miss or expired - fetch from DB
    String value = repository.findByKey(key).getValue();
    cache.put(key, new CachedEntry<>(value, System.currentTimeMillis()));
    
    return value;
}
```

### Race Condition Prevention
```java
cache.computeIfAbsent(key, k -> {
    String value = repository.findByKey(k).getValue();
    return new CachedEntry<>(value, System.currentTimeMillis());
});
```

### Size Limit Enforcement
```java
if (cache.size() >= maxSize) {
    // Find and remove oldest entry
    String oldestKey = findOldestEntry();
    cache.remove(oldestKey);
}
```