package com.example.ratelimiter.service;

import com.example.ratelimiter.config.RateLimiterProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.List;
import java.util.ArrayList;

@Service
public class RateLimiterService {

    @Autowired
    private RateLimiterProperties properties;

    // TODO: Choose appropriate data structure to track requests per client
    // Hint: You need to store timestamps of requests for each client
    private final ConcurrentHashMap<String, List<Long>> requestTimestamps = new ConcurrentHashMap<>();

    /**
     * Check if a request from the given client should be allowed.
     * 
     * This method must:
     * 1. Track the request timestamp for the client
     * 2. Remove expired timestamps outside the sliding window
     * 3. Check if the number of requests within the window exceeds the limit
     * 4. Be thread-safe for concurrent access
     * 
     * @param clientId The unique identifier for the client (e.g., IP address)
     * @return true if the request is allowed, false if rate limit is exceeded
     */
    public boolean allowRequest(String clientId) {
        // TODO: Implement the rate limiting logic here
        // 
        // Steps to implement:
        // 1. Get current timestamp
        // 2. Get or create the list of timestamps for this client
        // 3. Remove timestamps that are outside the current window
        // 4. Check if the remaining count is less than maxRequests
        // 5. If allowed, add the current timestamp and return true
        // 6. If not allowed, return false
        //
        // Remember: This must be thread-safe!
        
        throw new UnsupportedOperationException("Rate limiting logic not implemented yet");
    }

    /**
     * Clean up old entries to prevent memory leaks.
     * This method is called periodically or can be called manually in tests.
     */
    public void cleanup() {
        // TODO: Implement cleanup logic
        // Remove clients who have no requests in the current window
        
        throw new UnsupportedOperationException("Cleanup logic not implemented yet");
    }
}