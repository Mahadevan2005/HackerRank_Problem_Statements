package com.example.userprofile.validator;

import com.example.userprofile.dto.UserProfileRequest;
import com.example.userprofile.dto.ValidationResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class UserProfileValidatorTest {

    @Autowired
    private UserProfileValidator validator;

    // ==================== EMAIL VALIDATION TESTS ====================

    @Test
    @DisplayName("Should reject null email")
    void testNullEmail() {
        UserProfileRequest request = new UserProfileRequest(
                null, "validuser", null, null, null, null
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertFalse(result.isValid());
        assertTrue(result.getErrors().contains("Email is required"));
    }

    @Test
    @DisplayName("Should reject empty email")
    void testEmptyEmail() {
        UserProfileRequest request = new UserProfileRequest(
                "", "validuser", null, null, null, null
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertFalse(result.isValid());
        assertTrue(result.getErrors().contains("Email is required"));
    }

    @Test
    @DisplayName("Should reject invalid email format")
    void testInvalidEmailFormat() {
        UserProfileRequest request = new UserProfileRequest(
                "notanemail", "validuser", null, null, null, null
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertFalse(result.isValid());
        assertTrue(result.getErrors().contains("Invalid email format"));
    }

    @Test
    @DisplayName("Should normalize email to lowercase")
    void testEmailNormalization() {
        UserProfileRequest request = new UserProfileRequest(
                "John.Doe@Example.COM", "validuser", null, null, null, null
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertTrue(result.isValid());
        assertEquals("john.doe@example.com", result.getNormalizedData().get("email"));
    }

    @Test
    @DisplayName("Should accept valid email formats")
    void testValidEmailFormats() {
        String[] validEmails = {
                "user@example.com",
                "user.name@example.com",
                "user_name@example.co.uk",
                "user-name@example-domain.com",
                "user123@example123.com"
        };

        for (String email : validEmails) {
            UserProfileRequest request = new UserProfileRequest(
                    email, "validuser", null, null, null, null
            );
            ValidationResult result = validator.validateAndNormalize(request);
            assertTrue(result.isValid(), "Should accept valid email: " + email);
        }
    }

    // ==================== USERNAME VALIDATION TESTS ====================

    @Test
    @DisplayName("Should reject null username")
    void testNullUsername() {
        UserProfileRequest request = new UserProfileRequest(
                "user@example.com", null, null, null, null, null
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertFalse(result.isValid());
        assertTrue(result.getErrors().contains("Username is required"));
    }

    @Test
    @DisplayName("Should reject username shorter than 3 characters")
    void testUsernameTooShort() {
        UserProfileRequest request = new UserProfileRequest(
                "user@example.com", "ab", null, null, null, null
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertFalse(result.isValid());
        assertTrue(result.getErrors().contains("Username must be between 3 and 20 characters"));
    }

    @Test
    @DisplayName("Should reject username longer than 20 characters")
    void testUsernameTooLong() {
        UserProfileRequest request = new UserProfileRequest(
                "user@example.com", "thisusernameiswaytoolong", null, null, null, null
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertFalse(result.isValid());
        assertTrue(result.getErrors().contains("Username must be between 3 and 20 characters"));
    }

    @Test
    @DisplayName("Should reject username with special characters")
    void testUsernameWithSpecialCharacters() {
        UserProfileRequest request = new UserProfileRequest(
                "user@example.com", "user@name", null, null, null, null
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertFalse(result.isValid());
        assertTrue(result.getErrors().contains("Username can only contain letters, numbers, and underscores"));
    }

    @Test
    @DisplayName("Should reject username not starting with letter")
    void testUsernameNotStartingWithLetter() {
        UserProfileRequest request = new UserProfileRequest(
                "user@example.com", "123user", null, null, null, null
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertFalse(result.isValid());
        assertTrue(result.getErrors().contains("Username must start with a letter"));
    }

    @Test
    @DisplayName("Should reject username ending with underscore")
    void testUsernameEndingWithUnderscore() {
        UserProfileRequest request = new UserProfileRequest(
                "user@example.com", "username_", null, null, null, null
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertFalse(result.isValid());
        assertTrue(result.getErrors().contains("Username cannot end with an underscore"));
    }

    @Test
    @DisplayName("Should reject username with consecutive underscores")
    void testUsernameWithConsecutiveUnderscores() {
        UserProfileRequest request = new UserProfileRequest(
                "user@example.com", "user__name", null, null, null, null
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertFalse(result.isValid());
        assertTrue(result.getErrors().contains("Username cannot contain consecutive underscores"));
    }

    @Test
    @DisplayName("Should normalize username to lowercase")
    void testUsernameNormalization() {
        UserProfileRequest request = new UserProfileRequest(
                "user@example.com", "John_Doe", null, null, null, null
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertTrue(result.isValid());
        assertEquals("john_doe", result.getNormalizedData().get("username"));
    }

    @Test
    @DisplayName("Should accept valid username formats")
    void testValidUsernames() {
        String[] validUsernames = {
                "user",
                "user123",
                "user_name",
                "u_s_e_r",
                "username123"
        };

        for (String username : validUsernames) {
            UserProfileRequest request = new UserProfileRequest(
                    "user@example.com", username, null, null, null, null
            );
            ValidationResult result = validator.validateAndNormalize(request);
            assertTrue(result.isValid(), "Should accept valid username: " + username);
        }
    }

    // ==================== PHONE NUMBER VALIDATION TESTS ====================

    @Test
    @DisplayName("Should accept null phone number")
    void testNullPhoneNumber() {
        UserProfileRequest request = new UserProfileRequest(
                "user@example.com", "validuser", null, null, null, null
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertTrue(result.isValid());
        assertNull(result.getNormalizedData().get("phoneNumber"));
    }

    @Test
    @DisplayName("Should accept empty phone number")
    void testEmptyPhoneNumber() {
        UserProfileRequest request = new UserProfileRequest(
                "user@example.com", "validuser", "", null, null, null
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertTrue(result.isValid());
        assertNull(result.getNormalizedData().get("phoneNumber"));
    }

    @Test
    @DisplayName("Should reject invalid phone number format")
    void testInvalidPhoneNumber() {
        UserProfileRequest request = new UserProfileRequest(
                "user@example.com", "validuser", "123", null, null, null
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertFalse(result.isValid());
        assertTrue(result.getErrors().contains("Invalid phone number format"));
    }

    @Test
    @DisplayName("Should normalize phone number formats")
    void testPhoneNumberNormalization() {
        String[][] testCases = {
                {"(555) 123-4567", "5551234567"},
                {"555-123-4567", "5551234567"},
                {"5551234567", "5551234567"},
                {"+15551234567", "+15551234567"}
        };

        for (String[] testCase : testCases) {
            UserProfileRequest request = new UserProfileRequest(
                    "user@example.com", "validuser", testCase[0], null, null, null
            );
            ValidationResult result = validator.validateAndNormalize(request);
            assertTrue(result.isValid());
            assertEquals(testCase[1], result.getNormalizedData().get("phoneNumber"),
                    "Phone " + testCase[0] + " should normalize to " + testCase[1]);
        }
    }

    // ==================== BIO VALIDATION TESTS ====================

    @Test
    @DisplayName("Should accept null bio")
    void testNullBio() {
        UserProfileRequest request = new UserProfileRequest(
                "user@example.com", "validuser", null, null, null, null
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertTrue(result.isValid());
        assertNull(result.getNormalizedData().get("bio"));
    }

    @Test
    @DisplayName("Should reject bio exceeding 500 characters")
    void testBioTooLong() {
        String longBio = "a".repeat(501);
        UserProfileRequest request = new UserProfileRequest(
                "user@example.com", "validuser", null, longBio, null, null
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertFalse(result.isValid());
        assertTrue(result.getErrors().contains("Bio cannot exceed 500 characters"));
    }

    @Test
    @DisplayName("Should reject bio containing URLs")
    void testBioWithURL() {
        String[] biosWithURLs = {
                "Check out http://example.com",
                "Visit https://example.com",
                "Go to www.example.com"
        };

        for (String bio : biosWithURLs) {
            UserProfileRequest request = new UserProfileRequest(
                    "user@example.com", "validuser", null, bio, null, null
            );
            ValidationResult result = validator.validateAndNormalize(request);
            assertFalse(result.isValid(), "Should reject bio with URL: " + bio);
            assertTrue(result.getErrors().contains("Bio cannot contain URLs"));
        }
    }

    @Test
    @DisplayName("Should reject bio containing email addresses")
    void testBioWithEmail() {
        UserProfileRequest request = new UserProfileRequest(
                "user@example.com", "validuser", null, "Contact me at john@example.com", null, null
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertFalse(result.isValid());
        assertTrue(result.getErrors().contains("Bio cannot contain email addresses"));
    }

    @Test
    @DisplayName("Should normalize bio by trimming and removing excessive newlines")
    void testBioNormalization() {
        UserProfileRequest request = new UserProfileRequest(
                "user@example.com", "validuser", null, 
                "  Software engineer.\n\n\n\n\nLoves coding.  ", null, null
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertTrue(result.isValid());
        String normalizedBio = (String) result.getNormalizedData().get("bio");
        assertEquals("Software engineer.\n\nLoves coding.", normalizedBio);
    }

    // ==================== WEBSITE VALIDATION TESTS ====================

    @Test
    @DisplayName("Should accept null website")
    void testNullWebsite() {
        UserProfileRequest request = new UserProfileRequest(
                "user@example.com", "validuser", null, null, null, null
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertTrue(result.isValid());
        assertNull(result.getNormalizedData().get("website"));
    }

    @Test
    @DisplayName("Should reject website without protocol")
    void testWebsiteWithoutProtocol() {
        UserProfileRequest request = new UserProfileRequest(
                "user@example.com", "validuser", null, null, "example.com", null
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertFalse(result.isValid());
        assertTrue(result.getErrors().contains("Invalid website URL format"));
    }

    @Test
    @DisplayName("Should accept valid website URLs")
    void testValidWebsites() {
        String[] validWebsites = {
                "http://example.com",
                "https://example.com",
                "https://www.example.com",
                "https://example.com/path",
                "https://example.com/path?query=value"
        };

        for (String website : validWebsites) {
            UserProfileRequest request = new UserProfileRequest(
                    "user@example.com", "validuser", null, null, website, null
            );
            ValidationResult result = validator.validateAndNormalize(request);
            assertTrue(result.isValid(), "Should accept valid website: " + website);
        }
    }

    @Test
    @DisplayName("Should normalize website URL")
    void testWebsiteNormalization() {
        UserProfileRequest request = new UserProfileRequest(
                "user@example.com", "validuser", null, null, 
                "  HTTPS://Example.COM/Profile  ", null
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertTrue(result.isValid());
        assertEquals("https://example.com/Profile", result.getNormalizedData().get("website"));
    }

    // ==================== DATE OF BIRTH VALIDATION TESTS ====================

    @Test
    @DisplayName("Should accept null date of birth")
    void testNullDateOfBirth() {
        UserProfileRequest request = new UserProfileRequest(
                "user@example.com", "validuser", null, null, null, null
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertTrue(result.isValid());
        assertNull(result.getNormalizedData().get("dateOfBirth"));
    }

    @Test
    @DisplayName("Should reject future date of birth")
    void testFutureDateOfBirth() {
        LocalDate futureDate = LocalDate.now().plusDays(1);
        UserProfileRequest request = new UserProfileRequest(
                "user@example.com", "validuser", null, null, null, futureDate
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertFalse(result.isValid());
        assertTrue(result.getErrors().contains("Date of birth cannot be in the future"));
    }

    @Test
    @DisplayName("Should reject date of birth for user under 13 years old")
    void testUnderageDateOfBirth() {
        LocalDate underageDate = LocalDate.now().minusYears(12);
        UserProfileRequest request = new UserProfileRequest(
                "user@example.com", "validuser", null, null, null, underageDate
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertFalse(result.isValid());
        assertTrue(result.getErrors().contains("User must be at least 13 years old"));
    }

    @Test
    @DisplayName("Should reject date of birth older than 120 years")
    void testTooOldDateOfBirth() {
        LocalDate tooOld = LocalDate.now().minusYears(121);
        UserProfileRequest request = new UserProfileRequest(
                "user@example.com", "validuser", null, null, null, tooOld
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertFalse(result.isValid());
        assertTrue(result.getErrors().contains("Invalid date of birth"));
    }

    @Test
    @DisplayName("Should accept valid date of birth")
    void testValidDateOfBirth() {
        LocalDate validDate = LocalDate.now().minusYears(25);
        UserProfileRequest request = new UserProfileRequest(
                "user@example.com", "validuser", null, null, null, validDate
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertTrue(result.isValid());
        assertEquals(validDate, result.getNormalizedData().get("dateOfBirth"));
    }

    // ==================== INTEGRATION TESTS ====================

    @Test
    @DisplayName("Should validate complete valid profile")
    void testCompleteValidProfile() {
        UserProfileRequest request = new UserProfileRequest(
                "john.doe@example.com",
                "john_doe",
                "(555) 123-4567",
                "Software engineer and tech enthusiast.",
                "https://johndoe.com",
                LocalDate.now().minusYears(30)
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertTrue(result.isValid());
        assertTrue(result.getErrors().isEmpty());
        assertEquals("john.doe@example.com", result.getNormalizedData().get("email"));
        assertEquals("john_doe", result.getNormalizedData().get("username"));
        assertEquals("5551234567", result.getNormalizedData().get("phoneNumber"));
    }

    @Test
    @DisplayName("Should collect multiple validation errors")
    void testMultipleValidationErrors() {
        UserProfileRequest request = new UserProfileRequest(
                "invalid-email",
                "ab",
                "123",
                "Check out http://spam.com",
                "invalid-url",
                LocalDate.now().plusDays(1)
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertFalse(result.isValid());
        assertTrue(result.getErrors().size() >= 5, "Should have at least 5 errors");
    }

    @Test
    @DisplayName("Should validate minimal valid profile (only required fields)")
    void testMinimalValidProfile() {
        UserProfileRequest request = new UserProfileRequest(
                "user@example.com",
                "validuser",
                null, null, null, null
        );
        
        ValidationResult result = validator.validateAndNormalize(request);
        
        assertTrue(result.isValid());
        assertTrue(result.getErrors().isEmpty());
        assertNull(result.getNormalizedData().get("phoneNumber"));
        assertNull(result.getNormalizedData().get("bio"));
        assertNull(result.getNormalizedData().get("website"));
        assertNull(result.getNormalizedData().get("dateOfBirth"));
    }
}