package com.example.userprofile.controller;

import com.example.userprofile.dto.UserProfileRequest;
import com.example.userprofile.dto.ValidationResult;
import com.example.userprofile.service.UserProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profiles")
public class UserProfileController {

    @Autowired
    private UserProfileService userProfileService;

    @PostMapping
    public ResponseEntity<?> createProfile(@RequestBody UserProfileRequest request) {
        ValidationResult result = userProfileService.createProfile(request);
        
        if (!result.isValid()) {
            return ResponseEntity.badRequest().body(result.getErrors());
        }
        
        return ResponseEntity.status(HttpStatus.CREATED).body(result.getNormalizedData());
    }
}