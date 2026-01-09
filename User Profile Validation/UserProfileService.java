package com.example.userprofile.service;

import com.example.userprofile.dto.UserProfileRequest;
import com.example.userprofile.dto.ValidationResult;
import com.example.userprofile.entity.UserProfile;
import com.example.userprofile.repository.UserProfileRepository;
import com.example.userprofile.validator.UserProfileValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class UserProfileService {

    @Autowired
    private UserProfileRepository repository;

    @Autowired
    private UserProfileValidator validator;

    public ValidationResult createProfile(UserProfileRequest request) {
        ValidationResult result = validator.validateAndNormalize(request);
        
        if (!result.isValid()) {
            return result;
        }

        // Create profile using normalized data
        UserProfile profile = new UserProfile();
        profile.setEmail((String) result.getNormalizedData().get("email"));
        profile.setUsername((String) result.getNormalizedData().get("username"));
        profile.setPhoneNumber((String) result.getNormalizedData().get("phoneNumber"));
        profile.setBio((String) result.getNormalizedData().get("bio"));
        profile.setWebsite((String) result.getNormalizedData().get("website"));
        profile.setDateOfBirth((LocalDate) result.getNormalizedData().get("dateOfBirth"));

        repository.save(profile);
        return result;
    }
}