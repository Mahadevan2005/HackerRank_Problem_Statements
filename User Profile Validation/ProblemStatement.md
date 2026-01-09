# Java SpringBoot: User Profile Validator

In this project, there is a user management service for a social platform that accepts profile data through a REST API. The service needs input validation and normalization to prevent corrupt data. A validator skeleton exists with method signatures, but the validation logic is missing.

Here is an example of a user profile request:
```json
{
  "email": "John.Doe@Example.COM",
  "username": "John_Doe",
  "phoneNumber": "(555) 123-4567",
  "bio": "Software engineer.\n\n\n\nLoves coding.",
  "website": "HTTPS://Example.Com/profile"
}
```

Here is an example of a validation result:
```json
{
  "isValid": true,
  "errors": [],
  "normalizedData": {
    "email": "john.doe@example.com",
    "username": "john_doe",
    "phoneNumber": "5551234567",
    "bio": "Software engineer.\n\nLoves coding.",
    "website": "https://example.com/profile"
  }
}
```

The application should adhere to the following implementation requirements:

**Complete the `UserProfileValidator` implementation:**
- The `validateAndNormalize(UserProfileRequest request)` method must validate all fields and return a `ValidationResult`.
- If validation passes, `isValid` is `true`, `errors` is empty, and `normalizedData` contains sanitized values.
- If validation fails, `isValid` is `false`, `errors` contains all validation messages, and `normalizedData` is `null`.
- Implement individual validation methods: `validateEmail`, `validateUsername`, `validatePhoneNumber`, `validateBio`, `validateWebsite`.
- Do not use external validation libraries (javax.validation, Hibernate Validator).
- Implement using plain Java (String methods, regex, LocalDate API).

**Validation and Normalization Rules:**

**Email** (Required):
- Must not be null or empty
- Valid format: `local@domain.extension` with alphanumeric local part (1-64 chars) and valid domain with TLD
- Normalize: convert to lowercase
- Errors: "Email is required" or "Invalid email format"

**Username** (Required):
- Must not be null or empty
- Length: 3-20 characters
- Format: alphanumeric and underscores only, must start with letter, cannot end with underscore, no consecutive underscores
- Normalize: convert to lowercase
- Errors: "Username is required", "Username must be between 3 and 20 characters", "Username can only contain letters, numbers, and underscores", "Username must start with a letter", "Username cannot end with an underscore", "Username cannot contain consecutive underscores"

**Phone Number** (Optional):
- If provided, must match: `+1234567890`, `1234567890`, `(123) 456-7890`, or `123-456-7890`
- Normalize: strip formatting, keep digits (and leading + if present)
- Error: "Invalid phone number format"

**Bio** (Optional):
- Maximum 500 characters
- Cannot contain URLs (http://, https://, www.) or email addresses
- Normalize: trim whitespace, max 2 consecutive newlines
- Errors: "Bio cannot exceed 500 characters", "Bio cannot contain URLs", "Bio cannot contain email addresses"

**Website** (Optional):
- Must start with `http://` or `https://` with valid domain structure
- Normalize: lowercase domain, trim whitespace
- Error: "Invalid website URL format"

**Date of Birth** (Optional):
- Must be past date, user 13-120 years old
- Errors: "Date of birth cannot be in the future", "User must be at least 13 years old", "Invalid date of birth"

**Implementation Requirements:**
- Modify only `UserProfileValidator.java` to implement validation logic.
- Collect all validation errors (do not fail fast).
- Normalize data only if validation passes for that field.
- Handle null values gracefully for optional fields.
- Do not modify `UserProfileController`, `UserProfileService`, entity, DTO, or test files.

## Project Folder Structure
```
user-profile-service/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── example/
│   │   │           └── userprofile/
│   │   │               ├── UserProfileApplication.java
│   │   │               ├── controller/
│   │   │               │   └── UserProfileController.java
│   │   │               ├── dto/
│   │   │               │   ├── UserProfileRequest.java
│   │   │               │   └── ValidationResult.java
│   │   │               ├── entity/
│   │   │               │   └── UserProfile.java
│   │   │               ├── repository/
│   │   │               │   └── UserProfileRepository.java
│   │   │               ├── service/
│   │   │               │   └── UserProfileService.java
│   │   │               └── validator/
│   │   │                   └── UserProfileValidator.java
│   │   └── resources/
│   │       └── application.yml
│   └── test/
│       └── java/
│           └── com/
│               └── example/
│                   └── userprofile/
│                       └── validator/
│                           └── UserProfileValidatorTest.java