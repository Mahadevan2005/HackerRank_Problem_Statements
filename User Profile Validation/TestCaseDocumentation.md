# Test Case Specification
## User Profile Validator

---

## Coverage Matrix

| ID | Title | Type | Priority | Edge Case |
|----|-------|------|----------|-----------|
| TC-01 | Valid Profile with All Fields | Functional | P0 | No |
| TC-02 | Valid Profile with Required Only | Functional | P0 | No |
| TC-03 | Invalid Email Format | Validation | P0 | No |
| TC-04 | Invalid Username Format | Validation | P0 | No |
| TC-05 | Optional Field Validation | Validation | P1 | No |
| TC-06 | Email Normalization | Normalization | P0 | No |
| TC-07 | Username Normalization | Normalization | P0 | No |
| TC-08 | Phone Number Formats | Validation | P1 | Yes |
| TC-09 | Bio Content Restrictions | Validation | P1 | Yes |
| TC-10 | Multiple Validation Errors | Validation | P0 | No |
| TC-11 | Date of Birth Validation | Validation | P1 | Yes |
| TC-12 | Website URL Validation | Validation | P1 | Yes |
| TC-13 | Null and Empty Handling | Edge Case | P0 | Yes |
| TC-14 | Boundary Values | Boundary | P1 | Yes |
| TC-15 | Excessive Whitespace | Normalization | P1 | Yes |

**Coverage:** 15 test cases | Functional: 2 | Validation: 7 | Normalization: 3 | Edge Case: 2 | Boundary: 1

---

## Test Cases

### TC-01: Valid Profile with All Fields
| Field | Value |
|-------|-------|
| **Type** | Functional |
| **Purpose** | Verify complete valid profile passes validation |
| **Input** | `email: "user@example.com"`, `username: "john_doe"`, `phoneNumber: "(555) 123-4567"`, `bio: "Developer"`, `website: "https://example.com"`, `dateOfBirth: "2000-01-01"` |
| **Expected** | `isValid: true`, `errors: []`, `normalizedData` contains all fields normalized |
| **Validates** | Complete validation flow with all fields |

---

### TC-02: Valid Profile with Required Only
| Field | Value |
|-------|-------|
| **Type** | Functional |
| **Purpose** | Verify profile with only required fields is valid |
| **Input** | `email: "test@example.com"`, `username: "testuser"`, all optional fields null |
| **Expected** | `isValid: true`, `errors: []`, `normalizedData` contains email and username only |
| **Validates** | Optional fields are truly optional |

---

### TC-03: Invalid Email Format
| Field | Value |
|-------|-------|
| **Type** | Validation |
| **Purpose** | Verify invalid email formats are rejected |
| **Input** | Scenarios: `email: null`, `email: ""`, `email: "invalid"`, `email: "@example.com"`, `email: "user@"`, `email: "user@.com"` |
| **Expected** | `isValid: false`, `errors` contains "Email is required" or "Invalid email format" |
| **Validates** | Email validation rules and error messages |

---

### TC-04: Invalid Username Format
| Field | Value |
|-------|-------|
| **Type** | Validation |
| **Purpose** | Verify username format rules are enforced |
| **Input** | Scenarios: `username: "ab"` (too short), `username: "1user"` (starts with number), `username: "user_"` (ends with underscore), `username: "user__name"` (consecutive underscores), `username: "user-name"` (invalid char) |
| **Expected** | `isValid: false`, appropriate error messages for each violation |
| **Validates** | All username format rules |

---

### TC-05: Optional Field Validation
| Field | Value |
|-------|-------|
| **Type** | Validation |
| **Purpose** | Verify optional fields validate only when provided |
| **Input** | Valid email/username, invalid values in optional fields: `phoneNumber: "123"`, `bio: "[501 chars]"`, `website: "not-a-url"` |
| **Expected** | `isValid: false`, errors for invalid optional fields only |
| **Validates** | Optional field validation triggers only when present |

---

### TC-06: Email Normalization
| Field | Value |
|-------|-------|
| **Type** | Normalization |
| **Purpose** | Verify email is normalized to lowercase |
| **Input** | `email: "User.Name@EXAMPLE.COM"`, valid username |
| **Expected** | `isValid: true`, `normalizedData.email: "user.name@example.com"` |
| **Validates** | Email lowercase normalization |

---

### TC-07: Username Normalization
| Field | Value |
|-------|-------|
| **Type** | Normalization |
| **Purpose** | Verify username is normalized to lowercase |
| **Input** | Valid email, `username: "John_Doe_123"` |
| **Expected** | `isValid: true`, `normalizedData.username: "john_doe_123"` |
| **Validates** | Username lowercase normalization |

---

### TC-08: Phone Number Formats
| Field | Value |
|-------|-------|
| **Type** | Validation |
| **Purpose** | Verify all valid phone formats accepted and normalized |
| **Input** | Valid formats: `"(555) 123-4567"`, `"555-123-4567"`, `"5551234567"`, `"+15551234567"` |
| **Expected** | All valid, normalized to digits only (keep leading + if present) |
| **Validates** | Phone format acceptance and normalization |

---

### TC-09: Bio Content Restrictions
| Field | Value |
|-------|-------|
| **Type** | Validation |
| **Purpose** | Verify bio content rules enforced |
| **Input** | Scenarios: bio with "http://spam.com", bio with "user@spam.com", bio with 501 characters |
| **Expected** | `isValid: false`, errors: "Bio cannot contain URLs", "Bio cannot contain email addresses", "Bio cannot exceed 500 characters" |
| **Validates** | Bio content filtering and length limit |

---

### TC-10: Multiple Validation Errors
| Field | Value |
|-------|-------|
| **Type** | Validation |
| **Purpose** | Verify all errors collected (no fail-fast) |
| **Input** | `email: "invalid"`, `username: "ab"`, `phoneNumber: "123"`, `bio: "http://spam.com"` |
| **Expected** | `isValid: false`, `errors` contains all 4 validation messages |
| **Validates** | Error collection without early exit |

---

### TC-11: Date of Birth Validation
| Field | Value |
|-------|-------|
| **Type** | Validation |
| **Purpose** | Verify age restrictions enforced |
| **Input** | Scenarios: future date, date making user 12 years old, date making user 121 years old |
| **Expected** | `isValid: false`, appropriate error messages for each scenario |
| **Validates** | Age calculation and boundary enforcement |

---

### TC-12: Website URL Validation
| Field | Value |
|-------|-------|
| **Type** | Validation |
| **Purpose** | Verify website URL format rules |
| **Input** | Valid: `"https://example.com/path?query=1"`, Invalid: `"example.com"`, `"ftp://example.com"`, `"not a url"` |
| **Expected** | Valid cases pass, invalid cases fail with "Invalid website URL format" |
| **Validates** | URL format validation with protocol requirement |

---

### TC-13: Null and Empty Handling
| Field | Value |
|-------|-------|
| **Type** | Edge Case |
| **Purpose** | Verify null/empty value handling across all fields |
| **Input** | Required fields: null and empty string; Optional fields: null (should be valid) |
| **Expected** | Required null/empty fails, optional null succeeds |
| **Validates** | Proper null handling for required vs optional |

---

### TC-14: Boundary Values
| Field | Value |
|-------|-------|
| **Type** | Boundary |
| **Purpose** | Verify boundary conditions for length constraints |
| **Input** | Username: exactly 3 chars, exactly 20 chars, 2 chars, 21 chars; Email local: 64 chars, 65 chars; Bio: 500 chars, 501 chars |
| **Expected** | Values at limit pass, values exceeding limit fail |
| **Validates** | Precise boundary enforcement |

---

### TC-15: Excessive Whitespace Normalization
| Field | Value |
|-------|-------|
| **Type** | Normalization |
| **Purpose** | Verify whitespace normalization in bio |
| **Input** | `bio: "Line 1\n\n\n\n\nLine 2"` (5 newlines), `bio: "  Text with spaces  "` |
| **Expected** | `isValid: true`, bio normalized to max 2 newlines, trimmed spaces |
| **Validates** | Bio whitespace cleanup |

---

## Validation Rule Summary

| Field | Required | Length/Format | Normalization | Validation Checks |
|-------|----------|---------------|---------------|-------------------|
| Email | Yes | Valid email format | Lowercase | Null, empty, format |
| Username | Yes | 3-20 chars, alphanumeric + underscore | Lowercase | Null, empty, length, format, start/end/consecutive |
| Phone | No | Multiple formats accepted | Digits only (+ optional) | Format if provided |
| Bio | No | Max 500 chars | Trim, max 2 newlines | Length, no URLs, no emails |
| Website | No | Valid URL with protocol | Lowercase domain | Protocol, format if provided |
| DOB | No | Valid past date | None | Future, min age 13, max age 120 |

---

## Error Message Reference

| Condition | Error Message |
|-----------|---------------|
| Email null/empty | "Email is required" |
| Email invalid format | "Invalid email format" |
| Username null/empty | "Username is required" |
| Username length | "Username must be between 3 and 20 characters" |
| Username characters | "Username can only contain letters, numbers, and underscores" |
| Username start | "Username must start with a letter" |
| Username end | "Username cannot end with an underscore" |
| Username consecutive | "Username cannot contain consecutive underscores" |
| Phone format | "Invalid phone number format" |
| Bio length | "Bio cannot exceed 500 characters" |
| Bio URLs | "Bio cannot contain URLs" |
| Bio emails | "Bio cannot contain email addresses" |
| Website format | "Invalid website URL format" |
| DOB future | "Date of birth cannot be in the future" |
| DOB age minimum | "User must be at least 13 years old" |
| DOB invalid | "Invalid date of birth" |

---

## Normalization Examples

| Field | Input | Output |
|-------|-------|--------|
| Email | "User@EXAMPLE.COM" | "user@example.com" |
| Username | "John_Doe" | "john_doe" |
| Phone | "(555) 123-4567" | "5551234567" |
| Phone | "+1 555-123-4567" | "+15551234567" |
| Bio | "Text\n\n\n\n\nMore" | "Text\n\nMore" |
| Website | "HTTPS://Example.Com/Path" | "https://example.com/Path" |

---

## Test Execution

**Phase 1 (Core Validation):** TC-01, TC-02, TC-03, TC-04, TC-10  
**Phase 2 (Optional Fields):** TC-05, TC-08, TC-09, TC-11, TC-12  
**Phase 3 (Normalization & Edge Cases):** TC-06, TC-07, TC-13, TC-14, TC-15

**Pass Criteria:** Minimum 12/15 test cases must pass  
**Excellent:** All 15 test cases pass with clean implementation

---

## Scoring Rubric

| Category | Points | Criteria |
|----------|--------|----------|
| Required Field Validation | 30 | TC-01, TC-02, TC-03, TC-04 pass |
| Optional Field Validation | 25 | TC-05, TC-08, TC-09, TC-11, TC-12 pass |
| Normalization | 20 | TC-06, TC-07, TC-15 pass |
| Edge Cases & Boundaries | 15 | TC-10, TC-13, TC-14 pass |
| Code Quality | 10 | Clean regex, proper error handling, efficient logic |

**Total:** 100 points | **Pass:** 70+ | **Excellent:** 90+