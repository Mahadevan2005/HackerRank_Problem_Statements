# Test Case Specification
## API Rate Limiter Service

---

## Coverage Matrix

| ID | Title | Type | Priority | Edge Case |
|----|-------|------|----------|-----------|
| TC-01 | First Request Allowed | Functional | P0 | No |
| TC-02 | Multiple Requests Within Limit | Functional | P0 | No |
| TC-03 | Exceed Rate Limit | Functional | P0 | No |
| TC-04 | Sliding Window Expiry | Functional | P0 | Yes |
| TC-05 | Exact Boundary (Window Edge) | Boundary | P0 | Yes |
| TC-06 | Multiple Clients Independence | Functional | P1 | No |
| TC-07 | Concurrent Requests Same Client | Concurrency | P0 | Yes |
| TC-08 | Concurrent Requests Multiple Clients | Concurrency | P1 | No |
| TC-09 | Memory Cleanup | Performance | P1 | Yes |
| TC-10 | Zero and Negative Timestamps | Validation | P1 | Yes |

**Coverage:** 10 test cases | Functional: 5 | Boundary: 1 | Concurrency: 2 | Performance: 1 | Validation: 1

---

## Test Cases

### TC-01: First Request Allowed
| Field | Value |
|-------|-------|
| **Type** | Functional |
| **Purpose** | Verify first request from client is allowed |
| **Setup** | Clean state, `maxRequests: 5`, `windowSize: 60s` |
| **Input** | `clientId: "192.168.1.1"`, time: T=0 |
| **Expected** | `allowRequest()` returns `true` |
| **Validates** | Basic rate limiter initialization and first request handling |

---

### TC-02: Multiple Requests Within Limit
| Field | Value |
|-------|-------|
| **Type** | Functional |
| **Purpose** | Verify multiple requests within limit are allowed |
| **Setup** | `maxRequests: 5`, `windowSize: 60s` |
| **Input** | Client `192.168.1.1` makes 5 sequential requests at T=0, 10, 20, 30, 40 seconds |
| **Expected** | All 5 calls to `allowRequest()` return `true` |
| **Validates** | Request counting and limit enforcement |

---

### TC-03: Exceed Rate Limit
| Field | Value |
|-------|-------|
| **Type** | Functional |
| **Purpose** | Verify requests exceeding limit are rejected |
| **Setup** | `maxRequests: 5`, `windowSize: 60s` |
| **Input** | Client `192.168.1.1` makes 6 requests at T=0, 10, 20, 30, 40, 50 seconds |
| **Expected** | First 5 return `true`, 6th request returns `false` |
| **Validates** | Rate limit enforcement and rejection behavior |

---

### TC-04: Sliding Window Expiry
| Field | Value |
|-------|-------|
| **Type** | Functional |
| **Purpose** | Verify old requests expire and new requests allowed |
| **Setup** | `maxRequests: 5`, `windowSize: 60s` |
| **Input** | Client makes 5 requests at T=0, 10, 20, 30, 40s (limit reached), then request at T=65s |
| **Expected** | Request at T=65s returns `true` (request at T=0s expired) |
| **Validates** | Sliding window algorithm and timestamp expiration |

---

### TC-05: Exact Boundary (Window Edge)
| Field | Value |
|-------|-------|
| **Type** | Boundary |
| **Purpose** | Verify boundary condition at exact window edge |
| **Setup** | `maxRequests: 5`, `windowSize: 60s` |
| **Input** | Client makes 5 requests at T=0s, then requests at T=59s and T=60s |
| **Expected** | Request at T=59s returns `false` (within window), request at T=60s returns `true` (T=0 expired) |
| **Validates** | Window boundary calculation (inclusive/exclusive logic) |

---

### TC-06: Multiple Clients Independence
| Field | Value |
|-------|-------|
| **Type** | Functional |
| **Purpose** | Verify different clients have independent rate limits |
| **Setup** | `maxRequests: 5`, `windowSize: 60s` |
| **Input** | Client A makes 5 requests, Client B makes 5 requests (all within same time window) |
| **Expected** | All 10 requests return `true` (separate limits per client) |
| **Validates** | Client isolation and independent tracking |

---

### TC-07: Concurrent Requests Same Client
| Field | Value |
|-------|-------|
| **Type** | Concurrency |
| **Purpose** | Verify thread-safe handling of concurrent requests from same client |
| **Setup** | `maxRequests: 5`, `windowSize: 60s` |
| **Input** | 10 threads simultaneously call `allowRequest("192.168.1.1")` |
| **Expected** | Exactly 5 calls return `true`, exactly 5 return `false` |
| **Validates** | Thread safety and race condition prevention |

---

### TC-08: Concurrent Requests Multiple Clients
| Field | Value |
|-------|-------|
| **Type** | Concurrency |
| **Purpose** | Verify thread-safe handling across different clients |
| **Setup** | `maxRequests: 5`, `windowSize: 60s` |
| **Input** | 10 threads, each making requests for different clients concurrently |
| **Expected** | All requests return `true` (no interference between clients) |
| **Validates** | Concurrent multi-client handling without contention |

---

### TC-09: Memory Cleanup
| Field | Value |
|-------|-------|
| **Type** | Performance |
| **Purpose** | Verify expired tracking data is cleaned up |
| **Setup** | `maxRequests: 5`, `windowSize: 60s` |
| **Input** | 100 unique clients each make 1 request, wait 61 seconds, verify internal storage |
| **Expected** | After window expiry, no client data retained in memory for inactive clients |
| **Validates** | Memory management prevents unbounded growth |

---

### TC-10: Zero and Negative Timestamps
| Field | Value |
|-------|-------|
| **Type** | Validation |
| **Purpose** | Verify handling of edge cases in timestamp logic |
| **Setup** | `maxRequests: 5`, `windowSize: 60s` |
| **Input** | Simulate requests with timestamps at system boundaries (epoch start, etc.) |
| **Expected** | System handles edge cases gracefully without exceptions |
| **Validates** | Robustness of timestamp arithmetic |

---

## Algorithm Requirements

**Sliding Window Implementation:**
```
For each allowRequest(clientId):
1. Get current timestamp (System.currentTimeMillis())
2. Retrieve request history for clientId
3. Remove timestamps older than (currentTime - windowSize)
4. If remaining count < maxRequests:
   - Add current timestamp to history
   - Return true
5. Else:
   - Return false
```

**Thread Safety Requirements:**
- Use synchronized blocks or concurrent data structures
- Ensure atomicity of check-and-add operation
- Prevent race conditions during concurrent access

**Memory Management:**
- Remove expired timestamps during each check
- Consider periodic cleanup for inactive clients
- Prevent unbounded memory growth

---

## Configuration

| Property | Default | Description |
|----------|---------|-------------|
| `max-requests` | 5 | Maximum requests per client per window |
| `window-size-seconds` | 60 | Time window in seconds |

---

## Test Execution

**Phase 1 (Core Functionality):** TC-01, TC-02, TC-03, TC-04  
**Phase 2 (Edge Cases):** TC-05, TC-06, TC-10  
**Phase 3 (Advanced):** TC-07, TC-08, TC-09

**Pass Criteria:** Minimum 8/10 test cases must pass  
**Excellent:** All 10 test cases pass with efficient implementation

---

## Scoring Rubric

| Category | Points | Criteria |
|----------|--------|----------|
| Correctness | 40 | TC-01 to TC-06 pass (core functionality) |
| Thread Safety | 30 | TC-07, TC-08 pass (concurrent handling) |
| Memory Management | 15 | TC-09 passes (cleanup implementation) |
| Code Quality | 15 | Clean code, efficient data structures, TC-10 passes |

**Total:** 100 points | **Pass:** 70+ | **Excellent:** 90+