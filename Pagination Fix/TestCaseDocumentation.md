# Test Case Specification
## Fix Pagination Bugs

---

## Coverage Matrix

| ID | Title | Type | Priority | Bug Focus |
|----|-------|------|----------|-----------|
| TC-01 | Basic First Page | Functional | P0 | Offset calculation |
| TC-02 | Second Page Pagination | Functional | P0 | Offset calculation |
| TC-03 | Last Page Partial Results | Functional | P0 | Offset + boundary |
| TC-04 | Page Beyond Data | Edge Case | P0 | Bug 2 - Edge cases |
| TC-05 | Zero Page Size | Edge Case | P0 | Bug 2 - Size handling |
| TC-06 | Negative Page Number | Edge Case | P1 | Bug 2 - Page handling |
| TC-07 | Negative Page Size | Edge Case | P1 | Bug 2 - Size handling |
| TC-08 | Sort by Price Ascending | Functional | P0 | Bug 3 - Sorting |
| TC-09 | Sort by Price Descending | Functional | P0 | Bug 3 - Sort direction |
| TC-10 | Invalid Sort Field | Validation | P1 | Bug 3 - Default sorting |
| TC-11 | Case Insensitive Sort Direction | Validation | P1 | Bug 3 - Case handling |
| TC-12 | Total Pages Calculation | Metadata | P0 | Bug 4 - Math |
| TC-13 | HasNext Flag Accuracy | Metadata | P0 | Bug 4 - Navigation |
| TC-14 | HasPrevious Flag Accuracy | Metadata | P0 | Bug 4 - Navigation |
| TC-15 | Empty Database | Edge Case | P1 | All bugs combined |

**Coverage:** 15 test cases | Functional: 4 | Edge Case: 5 | Validation: 2 | Metadata: 3 | Combined: 1

---

## Test Cases

### TC-01: Basic First Page
| Field | Value |
|-------|-------|
| **Type** | Functional |
| **Purpose** | Verify first page returns correct items |
| **Setup** | Database with 25 products |
| **Input** | `page=0, size=10` |
| **Expected** | Returns products 1-10, `totalElements=25`, `totalPages=3`, `currentPage=0`, `pageSize=10`, `hasNext=true`, `hasPrevious=false` |
| **Validates** | Basic offset calculation (Bug 1) |

---

### TC-02: Second Page Pagination
| Field | Value |
|-------|-------|
| **Type** | Functional |
| **Purpose** | Verify middle page pagination works correctly |
| **Setup** | Database with 25 products |
| **Input** | `page=1, size=10` |
| **Expected** | Returns products 11-20, `currentPage=1`, `hasNext=true`, `hasPrevious=true` |
| **Validates** | Offset calculation for non-zero pages (Bug 1) |

---

### TC-03: Last Page Partial Results
| Field | Value |
|-------|-------|
| **Type** | Functional |
| **Purpose** | Verify last page with fewer items than size |
| **Setup** | Database with 25 products |
| **Input** | `page=2, size=10` |
| **Expected** | Returns 5 products (21-25), `currentPage=2`, `pageSize=10`, `hasNext=false`, `hasPrevious=true` |
| **Validates** | Partial page handling and boundary detection (Bug 1 + Bug 4) |

---

### TC-04: Page Beyond Data
| Field | Value |
|-------|-------|
| **Type** | Edge Case |
| **Purpose** | Verify requesting page beyond available data |
| **Setup** | Database with 25 products |
| **Input** | `page=10, size=10` |
| **Expected** | Returns empty list, `totalElements=25`, `totalPages=3`, `hasNext=false` |
| **Validates** | Out of bounds handling (Bug 2) |

---

### TC-05: Zero Page Size
| Field | Value |
|-------|-------|
| **Type** | Edge Case |
| **Purpose** | Verify zero size defaults to 10 |
| **Setup** | Database with 25 products |
| **Input** | `page=0, size=0` |
| **Expected** | Returns 10 products, `pageSize=10`, `totalPages=3` |
| **Validates** | Size validation and default (Bug 2) |

---

### TC-06: Negative Page Number
| Field | Value |
|-------|-------|
| **Type** | Edge Case |
| **Purpose** | Verify negative page treated as page 0 |
| **Setup** | Database with 25 products |
| **Input** | `page=-1, size=10` |
| **Expected** | Returns products 1-10, `currentPage=0`, `hasPrevious=false` |
| **Validates** | Negative page handling (Bug 2) |

---

### TC-07: Negative Page Size
| Field | Value |
|-------|-------|
| **Type** | Edge Case |
| **Purpose** | Verify negative size defaults to 10 |
| **Setup** | Database with 25 products |
| **Input** | `page=0, size=-5` |
| **Expected** | Returns 10 products, `pageSize=10` |
| **Validates** | Negative size handling (Bug 2) |

---

### TC-08: Sort by Price Ascending
| Field | Value |
|-------|-------|
| **Type** | Functional |
| **Purpose** | Verify ascending sort works correctly |
| **Setup** | Database with products at various prices |
| **Input** | `page=0, size=10, sortBy=price, sortDirection=asc` |
| **Expected** | Products ordered by price lowest to highest |
| **Validates** | Basic sorting functionality (Bug 3) |

---

### TC-09: Sort by Price Descending
| Field | Value |
|-------|-------|
| **Type** | Functional |
| **Purpose** | Verify descending sort works correctly |
| **Setup** | Database with products at various prices |
| **Input** | `page=0, size=10, sortBy=price, sortDirection=desc` |
| **Expected** | Products ordered by price highest to lowest |
| **Validates** | Sort direction application (Bug 3) |

---

### TC-10: Invalid Sort Field
| Field | Value |
|-------|-------|
| **Type** | Validation |
| **Purpose** | Verify invalid sortBy defaults to name |
| **Setup** | Database with 25 products |
| **Input** | `page=0, size=10, sortBy=invalidField, sortDirection=asc` |
| **Expected** | Products sorted by name (default), no error |
| **Validates** | Sort field validation (Bug 3) |

---

### TC-11: Case Insensitive Sort Direction
| Field | Value |
|-------|-------|
| **Type** | Validation |
| **Purpose** | Verify sort direction is case-insensitive |
| **Setup** | Database with products |
| **Input** | Scenarios: `sortDirection=DESC`, `sortDirection=AsC`, `sortDirection=DeSc` |
| **Expected** | All variants work correctly, parsed case-insensitively |
| **Validates** | Case handling in sort direction (Bug 3) |

---

### TC-12: Total Pages Calculation
| Field | Value |
|-------|-------|
| **Type** | Metadata |
| **Purpose** | Verify totalPages calculated correctly |
| **Setup** | Various scenarios: 25 products with different sizes |
| **Input** | Scenarios: `size=10` (expect 3 pages), `size=7` (expect 4 pages), `size=30` (expect 1 page) |
| **Expected** | `totalPages = ceil(totalElements / size)` |
| **Validates** | Ceiling division for total pages (Bug 4) |

---

### TC-13: HasNext Flag Accuracy
| Field | Value |
|-------|-------|
| **Type** | Metadata |
| **Purpose** | Verify hasNext flag is accurate |
| **Setup** | Database with 25 products, size=10 |
| **Input** | Scenarios: `page=0` (expect true), `page=1` (expect true), `page=2` (expect false) |
| **Expected** | `hasNext = (currentPage < totalPages - 1)` |
| **Validates** | hasNext calculation (Bug 4) |

---

### TC-14: HasPrevious Flag Accuracy
| Field | Value |
|-------|-------|
| **Type** | Metadata |
| **Purpose** | Verify hasPrevious flag is accurate |
| **Setup** | Database with 25 products, size=10 |
| **Input** | Scenarios: `page=0` (expect false), `page=1` (expect true), `page=2` (expect true) |
| **Expected** | `hasPrevious = (currentPage > 0)` |
| **Validates** | hasPrevious calculation (Bug 4) |

---

### TC-15: Empty Database
| Field | Value |
|-------|-------|
| **Type** | Edge Case |
| **Purpose** | Verify pagination with no data |
| **Setup** | Empty database (0 products) |
| **Input** | `page=0, size=10` |
| **Expected** | Returns empty list, `totalElements=0`, `totalPages=0`, `hasNext=false`, `hasPrevious=false` |
| **Validates** | All bugs with zero data scenario |

---

## Bug Categories

### Bug 1: Incorrect Offset Calculation
**Affected Test Cases:** TC-01, TC-02, TC-03

**Symptom:** Wrong products returned for each page

**Root Cause:** Offset formula incorrect (e.g., using `page * size + 1` instead of `page * size`)

**Fix Validation:** Each page should return the correct range of products

---

### Bug 2: Edge Case Failures
**Affected Test Cases:** TC-04, TC-05, TC-06, TC-07, TC-15

**Symptoms:**
- Exception thrown when page exceeds data
- Invalid size/page values not sanitized
- Zero or negative inputs not handled

**Root Causes:**
- Missing bounds checking
- No default value fallback
- No input sanitization

**Fix Validation:** All edge cases handled gracefully with sensible defaults

---

### Bug 3: Sorting Issues
**Affected Test Cases:** TC-08, TC-09, TC-10, TC-11

**Symptoms:**
- Sort direction ignored
- Invalid sort fields cause errors
- Case-sensitive parsing

**Root Causes:**
- Sort direction not passed to query
- No validation on sortBy field
- String comparison case-sensitive

**Fix Validation:** Sorting works for all fields, directions, and handles invalid inputs

---

### Bug 4: Metadata Inconsistencies
**Affected Test Cases:** TC-12, TC-13, TC-14, TC-03

**Symptoms:**
- totalPages incorrect (integer division issue)
- hasNext/hasPrevious flags wrong
- Metadata doesn't match content

**Root Causes:**
- Using integer division instead of ceiling
- Wrong comparison operators
- Metadata calculated before applying defaults

**Fix Validation:** All metadata fields accurate for every scenario

---

## Expected Behavior Summary

| Scenario | Input | Expected Behavior |
|----------|-------|-------------------|
| Valid page/size | `page=1, size=10` | Returns correct 10 items for page 1 |
| Page beyond data | `page=100, size=10` | Returns empty list, no error |
| Size = 0 | `size=0` | Treated as size=10 |
| Size negative | `size=-5` | Treated as size=10 |
| Page negative | `page=-1` | Treated as page=0 |
| Invalid sortBy | `sortBy=xyz` | Defaults to "name" |
| Invalid sortDirection | `sortDirection=xyz` | Defaults to "asc" |
| Case variant direction | `sortDirection=DESC` | Parsed correctly (case-insensitive) |
| Empty database | Any request | Returns empty with totalElements=0 |

---

## Offset Calculation Reference

| Page | Size | Offset | Items Returned (1-indexed) |
|------|------|--------|----------------------------|
| 0 | 10 | 0 | 1-10 |
| 1 | 10 | 10 | 11-20 |
| 2 | 10 | 20 | 21-30 |
| 0 | 5 | 0 | 1-5 |
| 3 | 5 | 15 | 16-20 |

**Formula:** `offset = page * size`

---

## Metadata Calculation Reference

| Total Elements | Size | Total Pages |
|----------------|------|-------------|
| 25 | 10 | 3 |
| 25 | 5 | 5 |
| 25 | 30 | 1 |
| 10 | 10 | 1 |
| 0 | 10 | 0 |

**Formula:** `totalPages = (int) Math.ceil((double) totalElements / size)`

---

## Test Execution

**Phase 1 (Offset Bugs):** TC-01, TC-02, TC-03  
**Phase 2 (Edge Cases):** TC-04, TC-05, TC-06, TC-07, TC-15  
**Phase 3 (Sorting):** TC-08, TC-09, TC-10, TC-11  
**Phase 4 (Metadata):** TC-12, TC-13, TC-14

**Pass Criteria:** All 15 test cases must pass  
**Debugging:** Run tests individually to isolate specific bugs

---

## Scoring Rubric

| Category | Points | Criteria |
|----------|--------|----------|
| Offset Calculation | 30 | TC-01, TC-02, TC-03 pass |
| Edge Case Handling | 30 | TC-04, TC-05, TC-06, TC-07, TC-15 pass |
| Sorting Functionality | 20 | TC-08, TC-09, TC-10, TC-11 pass |
| Metadata Accuracy | 20 | TC-12, TC-13, TC-14 pass |

**Total:** 100 points | **Pass:** All tests must pass (bug fix challenge)