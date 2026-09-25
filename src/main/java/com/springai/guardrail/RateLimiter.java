package com.springai.guardrail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/** Rate limiter to prevent abuse of tool invocations. */
@Component
public class RateLimiter {
    private static final Logger logger = LoggerFactory.getLogger(RateLimiter.class);
    private static final long WINDOW_MILLIS = TimeUnit.MINUTES.toMillis(1);

    @Value("${guardrail.rate-limit.requests-per-minute:60}")
    private int requestsPerMinute;

    @Value("${guardrail.rate-limit.enabled:true}")
    private boolean rateLimitEnabled;

    private final ConcurrentHashMap<String, RateLimitBucket> buckets = new ConcurrentHashMap<>();

    public void checkRateLimit(String clientIdentifier) {
        if (!rateLimitEnabled) {
            return;
        }
        RateLimitBucket bucket = buckets.computeIfAbsent(clientIdentifier,
                ignored -> new RateLimitBucket(requestsPerMinute));
        if (!bucket.allowRequest()) {
            logger.warn("Rate limit exceeded for client: {}", clientIdentifier);
            throw new ToolGuardrailException("RATE_LIMIT",
                    String.format("Rate limit exceeded. Maximum %d requests per minute allowed", requestsPerMinute));
        }
        logger.debug("Rate limit check passed for client: {}", clientIdentifier);
    }

    private static final class RateLimitBucket {
        private final int maxRequests;
        private long windowStart = System.currentTimeMillis();
        private final AtomicInteger requestCount = new AtomicInteger();

        private RateLimitBucket(int maxRequests) {
            this.maxRequests = maxRequests;
        }

        private synchronized boolean allowRequest() {
            long now = System.currentTimeMillis();
            if (now - windowStart >= WINDOW_MILLIS) {
                windowStart = now;
                requestCount.set(0);
            }
            return requestCount.incrementAndGet() <= maxRequests;
        }
    }
}
