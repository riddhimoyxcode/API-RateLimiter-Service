package com.evolving.rateLimiter.service;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.evolving.rateLimiter.dto.RateLimitResponse;
import com.evolving.rateLimiter.model.TokenBucket;
@Service
public class RateLimiterService {
    private final Map<String, TokenBucket> bucketMap= new ConcurrentHashMap<>();
    
    // CHECKS IF A REQUEST IS ALLOWED FOR A GIVEN USER KEY, AND RETURNS A RESPONSE WITH THE RESULT AND RATE LIMITING DETAILS
    public RateLimitResponse checkRateLimit(String userKey) {
        bucketMap.putIfAbsent(userKey, new TokenBucket(10, 0.2)); // IF THE USER KEY IS NOT ALREADY PRESENT IN THE MAP, IT CREATES A NEW TOKEN BUCKET WITH A CAPACITY OF 10 TOKENS AND A REFILL RATE OF 0.2 TOKENS PER SECOND
        TokenBucket bucket = bucketMap.get(userKey);// RETRIEVES THE TOKEN BUCKET ASSOCIATED WITH THE USER KEY FROM THE MAP
        boolean allowed = bucket.allowRequest();// CHECKS IF A REQUEST IS ALLOWED BY CALLING THE allowRequest() METHOD ON THE TOKEN BUCKET, WHICH REFILLS TOKENS AS NEEDED AND DETERMINES IF THERE ARE ENOUGH TOKENS TO ALLOW THE REQUEST
        int limit = bucket.getCapacity(); // GETS THE MAXIMUM CAPACITY OF THE TOKEN BUCKET, WHICH REPRESENTS THE RATE LIMIT
        int remainingTokens = (int) bucket.getTokens(); // GETS THE CURRENT NUMBER OF TOKENS AVAILABLE IN THE BUCKET, WHICH INDICATES HOW MANY MORE REQUESTS CAN BE MADE BEFORE HITTING THE RATE LIMIT
        long resetTime = bucket.getNextRefillTimeMillis();// GETS THE TIME IN MILLISECONDS UNTIL THE NEXT REFILL OF TOKENS, WHICH CAN BE USED TO INFORM THE CLIENT WHEN THEY CAN MAKE THE NEXT REQUEST WITHOUT HITTING THE RATE LIMIT
        return new RateLimitResponse(allowed, remainingTokens, resetTime, limit); // RETURNS A NEW RateLimitResponse OBJECT CONTAINING THE RESULT OF THE RATE LIMIT CHECK (ALLOWED OR NOT), THE NUMBER OF REMAINING TOKENS, THE TIME UNTIL THE NEXT REFILL, AND THE MAXIMUM CAPACITY OF THE BUCKET
    }

    // PROVIDES A METHOD TO RETRIEVE THE TOKEN BUCKET FOR A GIVEN USER KEY, CREATING ONE IF IT DOES NOT ALREADY EXIST
    public TokenBucket getBucket(String userKey) {
         bucketMap.putIfAbsent(userKey, new TokenBucket(10, 0.2));
            return bucketMap.get(userKey);
    }

    // RESETS THE TOKEN BUCKET FOR A GIVEN USER KEY BY CREATING A NEW TOKEN BUCKET WITH THE SAME CAPACITY AND REFILL RATE, EFFECTIVELY CLEARING ANY EXISTING TOKENS AND STARTING FRESH
    public void resetBucket(String userKey) {
        bucketMap.put(userKey, new TokenBucket(10, 0.2));
    }

    public void resetUser(String userKey) {
        bucketMap.remove(userKey);
    }
}