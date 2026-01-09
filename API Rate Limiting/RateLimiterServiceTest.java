package com.example.ratelimiter.service;

import com.example.ratelimiter.config.RateLimiterProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class RateLimiterServiceTest {

    @Autowired
    private RateLimiterService rateLimiterService;

    @Autowired
    private RateLimiterProperties properties;

    @BeforeEach
    void setUp() {
        // Reset the rate limiter state before each test
        rateLimiterService.cleanup();
    }

    @Test
    @DisplayName("Should allow requests within rate limit")
    void testAllowRequestsWithinLimit() {
        String clientId = "192.168.1.1";
        int maxRequests = properties.getMaxRequests();

        // Make requests up to the limit
        for (int i = 0; i < maxRequests; i++) {
            assertTrue(rateLimiterService.allowRequest(clientId),
                    "Request " + (i + 1) + " should be allowed");
        }
    }

    @Test
    @DisplayName("Should block requests exceeding rate limit")
    void testBlockRequestsExceedingLimit() {
        String clientId = "192.168.1.2";
        int maxRequests = properties.getMaxRequests();

        // Make requests up to the limit
        for (int i = 0; i < maxRequests; i++) {
            rateLimiterService.allowRequest(clientId);
        }

        // The next request should be blocked
        assertFalse(rateLimiterService.allowRequest(clientId),
                "Request exceeding limit should be blocked");
    }

    @Test
    @DisplayName("Should allow requests after window expires")
    void testAllowRequestsAfterWindowExpires() throws InterruptedException {
        String clientId = "192.168.1.3";
        int maxRequests = properties.getMaxRequests();
        int windowSizeSeconds = properties.getWindowSizeSeconds();

        // Make requests up to the limit
        for (int i = 0; i < maxRequests; i++) {
            rateLimiterService.allowRequest(clientId);
        }

        // Next request should be blocked
        assertFalse(rateLimiterService.allowRequest(clientId));

        // Wait for window to expire (add 1 second buffer)
        Thread.sleep((windowSizeSeconds + 1) * 1000L);

        // Now request should be allowed
        assertTrue(rateLimiterService.allowRequest(clientId),
                "Request should be allowed after window expires");
    }

    @Test
    @DisplayName("Should use sliding window, not fixed window")
    void testSlidingWindow() throws InterruptedException {
        String clientId = "192.168.1.4";
        int maxRequests = properties.getMaxRequests();

        // Make first request
        assertTrue(rateLimiterService.allowRequest(clientId));

        // Wait 2 seconds
        Thread.sleep(2000);

        // Make remaining requests to reach limit
        for (int i = 1; i < maxRequests; i++) {
            assertTrue(rateLimiterService.allowRequest(clientId));
        }

        // This should be blocked (5 requests in current window)
        assertFalse(rateLimiterService.allowRequest(clientId));

        // Wait 3 more seconds (total 5 seconds from first request)
        // But we're still within 60 seconds of the 2nd-5th requests
        Thread.sleep(3000);

        // Should still be blocked because we're within window of requests 2-5
        assertFalse(rateLimiterService.allowRequest(clientId));
    }

    @Test
    @DisplayName("Should handle multiple clients independently")
    void testMultipleClientsIndependent() {
        String client1 = "192.168.1.5";
        String client2 = "192.168.1.6";
        int maxRequests = properties.getMaxRequests();

        // Exhaust client1's limit
        for (int i = 0; i < maxRequests; i++) {
            rateLimiterService.allowRequest(client1);
        }

        // Client1 should be blocked
        assertFalse(rateLimiterService.allowRequest(client1));

        // Client2 should still be allowed
        assertTrue(rateLimiterService.allowRequest(client2),
                "Different client should have independent rate limit");
    }

    @Test
    @DisplayName("Should be thread-safe under concurrent requests")
    void testConcurrentRequests() throws InterruptedException {
        String clientId = "192.168.1.7";
        int maxRequests = properties.getMaxRequests();
        int totalThreads = 20;
        
        ExecutorService executor = Executors.newFixedThreadPool(totalThreads);
        CountDownLatch latch = new CountDownLatch(totalThreads);
        AtomicInteger allowedCount = new AtomicInteger(0);

        // Submit concurrent requests
        for (int i = 0; i < totalThreads; i++) {
            executor.submit(() -> {
                try {
                    if (rateLimiterService.allowRequest(clientId)) {
                        allowedCount.incrementAndGet();
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        // Exactly maxRequests should be allowed, no more
        assertEquals(maxRequests, allowedCount.get(),
                "Exactly " + maxRequests + " requests should be allowed under concurrent access");
    }

    @Test
    @DisplayName("Should cleanup expired client data")
    void testCleanupExpiredData() throws InterruptedException {
        String clientId = "192.168.1.8";
        
        // Make a request
        rateLimiterService.allowRequest(clientId);

        // Wait for window to expire
        Thread.sleep((properties.getWindowSizeSeconds() + 1) * 1000L);

        // Run cleanup
        rateLimiterService.cleanup();

        // Make new request - should be allowed (fresh start)
        assertTrue(rateLimiterService.allowRequest(clientId));
    }

    @Test
    @DisplayName("Should handle edge case of exactly at window boundary")
    void testWindowBoundary() throws InterruptedException {
        String clientId = "192.168.1.9";
        int maxRequests = properties.getMaxRequests();

        // Make first request
        long startTime = System.currentTimeMillis();
        rateLimiterService.allowRequest(clientId);

        // Make remaining requests immediately
        for (int i = 1; i < maxRequests; i++) {
            rateLimiterService.allowRequest(clientId);
        }

        // Next should be blocked
        assertFalse(rateLimiterService.allowRequest(clientId));

        // Calculate exact time to wait
        long elapsedMs = System.currentTimeMillis() - startTime;
        long windowMs = properties.getWindowSizeSeconds() * 1000L;
        long waitTimeMs = windowMs - elapsedMs + 100; // Add 100ms buffer

        Thread.sleep(waitTimeMs);

        // Now should be allowed
        assertTrue(rateLimiterService.allowRequest(clientId));
    }

    @Test
    @DisplayName("Should handle rapid successive requests correctly")
    void testRapidSuccessiveRequests() {
        String clientId = "192.168.1.10";
        int maxRequests = properties.getMaxRequests();
        
        // Make rapid requests
        for (int i = 0; i < maxRequests * 2; i++) {
            boolean allowed = rateLimiterService.allowRequest(clientId);
            
            if (i < maxRequests) {
                assertTrue(allowed, "Request " + (i + 1) + " should be allowed");
            } else {
                assertFalse(allowed, "Request " + (i + 1) + " should be blocked");
            }
        }
    }
}