# Java SpringBoot: API Rate Limiter

In this project, there is a Spring Boot microservice that exposes REST APIs for managing user resources. The service needs a rate limiting mechanism to prevent clients from making excessive requests. A partial implementation exists with configuration and controller integration already in place.

Here is an example of the rate limiter configuration:
```yaml
rate-limiter:
  max-requests: 5
  window-size-seconds: 60
```

Here is an example of the expected behavior:
```json
Request within limit:
{"id": 1, "name": "John", "email": "john@example.com"}

Request exceeding limit:
{"error": "Rate limit exceeded. Try again later."}
```

The application should adhere to the following implementation requirements:

**Complete the `RateLimiterService` implementation:**
- The `allowRequest(String clientId)` method must return `true` if the client can proceed, or `false` if the rate limit is exceeded.
- Track requests per client (identified by IP address) using a sliding window algorithm over `windowSizeInSeconds`.
- Each client can make at most `maxRequests` requests within the time window.
- When the limit is exceeded, return `false`, causing the controller to return HTTP status **429** with the error message shown above.
- When within limits, return `true`, allowing the request to proceed with HTTP status **200**.
- The implementation must be thread-safe for concurrent requests from multiple clients.
- Automatically clean up expired tracking data to prevent memory leaks.

**Implementation Requirements:**
- Modify only `RateLimiterService.java` to complete the TODOs.
- Use appropriate data structures for efficient request tracking and cleanup.
- Implement sliding window logic (not fixed window).
- Ensure thread-safety using proper synchronization mechanisms.
- Do not modify `UserController`, `RateLimiterInterceptor`, `WebConfig`, or test files.

**Algorithm Specification:**
- Use sliding window: a request is allowed if fewer than `maxRequests` occurred in the last `windowSizeInSeconds`.
- A request is allowed if the count is below `maxRequests`.
- Ensure expired data does not affect current decisions or consume unbounded memory

**Example Scenario:**

Given `max-requests: 5` and `window-size-seconds: 60`:

Client `192.168.1.1` makes requests at times (in seconds): 0, 10, 20, 30, 40
- Request 1-5: Allowed (count ≤ 5)
- Request at 50s: Rejected (5 requests still in 60s window)
- Request at 65s: Allowed (request at 0s expired, now 4 in window)

**Time Window:** 
- Measured in seconds via configuration
- Implementation should use milliseconds internally (`System.currentTimeMillis()`)
- A request at time T considers all requests from (T - windowSizeInSeconds) to T

## Project Folder Structure

```
rate-limiter-service/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── example/
│   │   │           └── ratelimiter/
│   │   │               ├── RateLimiterApplication.java
│   │   │               ├── config/
│   │   │               │   ├── RateLimiterProperties.java
│   │   │               │   └── WebConfig.java
│   │   │               ├── controller/
│   │   │               │   └── UserController.java
│   │   │               ├── interceptor/
│   │   │               │   └── RateLimiterInterceptor.java
│   │   │               └── service/
│   │   │                   └── RateLimiterService.java
│   │   └── resources/
│   │       └── application.yml
│   └── test/
│       └── java/
│           └── com/
│               └── example/
│                   └── ratelimiter/
│                       └── service/
│                           └── RateLimiterServiceTest.java
```