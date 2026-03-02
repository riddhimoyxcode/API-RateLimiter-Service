package com.evolving.rateLimiter.model;

public class TokenBucket {
    private int capacity;
    private double tokens;
    private long lastRefillTimestamp;
    private double refillRatePerSecond; 

    public TokenBucket(int capacity, double refillRatePerSecond) {
        this.capacity = capacity; //MAX CAPACITY
        this.tokens = capacity;  //CURRENT BALANCE
        this.lastRefillTimestamp = System.currentTimeMillis(); //STORES THE EXACT TIME THE BUCKET WAS LAST CHECKED
        this.refillRatePerSecond = refillRatePerSecond; 
    }

    public synchronized boolean allowRequest() { // IN SIMPLER TERMS, THIS METHOD CHECKS IF A REQUEST CAN BE ALLOWED BASED ON THE CURRENT NUMBER OF TOKENS IN THE BUCKET. IT FIRST CALLS refillTokens() TO UPDATE THE TOKEN COUNT BASED ON THE TIME ELAPSED SINCE THE LAST CHECK, THEN DETERMINES IF THERE ARE ENOUGH TOKENS TO ALLOW THE REQUEST (AT LEAST 1 TOKEN). IF A REQUEST IS ALLOWED, IT DECREASES THE TOKEN COUNT BY 1 AND RETURNS TRUE; OTHERWISE, IT RETURNS FALSE.
        
        refillTokens(); // REFILLS THE TOKENS BASED ON THE TIME ELAPSED SINCE THE LAST CHECK
        if (tokens >= 1) { // CHECKS IF THERE ARE ENOUGH TOKENS TO ALLOW THE REQUEST (AT LEAST 1 TOKEN)
            tokens -= 1; // DECREASES THE TOKEN COUNT BY 1 TO ACCOUNT FOR THE ALLOWED REQUEST
            return true; // RETURNS TRUE TO INDICATE THAT THE REQUEST IS ALLOWED
        }
        return false;// RETURNS FALSE TO INDICATE THAT THE REQUEST IS NOT ALLOWED DUE TO INSUFFICIENT TOKENS
    }

    private void refillTokens() {
        long now = System.currentTimeMillis(); //GETS THE CURRENT TIME IN MILLISECONDS
        double tokensToAdd = ((now - lastRefillTimestamp) / 1000.0) * refillRatePerSecond; //CALCULATES THE NUMBER OF TOKENS TO ADD BASED ON THE TIME ELAPSED SINCE THE LAST REFILL
        tokens = Math.min(capacity, tokens + tokensToAdd); //UPDATES THE TOKEN COUNT, ENSURING IT DOES NOT EXCEED THE CAPACITY
        lastRefillTimestamp = now; //UPDATES THE LAST REFILL TIMESTAMP TO THE CURRENT TIME
    }

    public int getCapacity() {
        return capacity;
    }

    public double getTokens() {
        return tokens;
    }

    public long getResetTimeSeconds(){
        if(tokens >= capacity) { //IF THE NUMBER OF TOKENS IN THE BUCKET IS GREATER THAN OR EQUAL TO THE CAPACITY, IT MEANS THE BUCKET IS FULL AND THEREFORE NO TIME IS NEEDED FOR REFILLING. IN THIS CASE, THE METHOD RETURNS 0 TO INDICATE THAT THERE IS NO WAIT TIME BEFORE THE NEXT REQUEST CAN BE ALLOWED.
            return 0; 
        }
        double missingTokens = capacity - tokens; //CALCULATES THE NUMBER OF TOKENS MISSING TO REACH FULL CAPACITY BY SUBTRACTING THE CURRENT NUMBER OF TOKENS FROM THE CAPACITY
        return (long) Math.ceil(missingTokens / refillRatePerSecond);
        }
    
        
        public long getNextRefillTimeMillis() { //THIS METHOD CALCULATES THE TIME IN MILLISECONDS UNTIL THE NEXT REFILL OF TOKENS OCCURS. IF THE NUMBER OF TOKENS IN THE BUCKET IS GREATER THAN OR EQUAL TO THE CAPACITY, IT RETURNS 0, INDICATING THAT THE BUCKET IS FULL AND NO WAIT TIME IS NEEDED. OTHERWISE, IT CALCULATES THE NUMBER OF MISSING TOKENS AND DETERMINES HOW LONG IT WILL TAKE TO REFILL THOSE TOKENS BASED ON THE REFILL RATE, THEN RETURNS THE CURRENT TIME PLUS THE CALCULATED WAIT TIME IN MILLISECONDS.
        double missingTokens = capacity - tokens;
        if (missingTokens <= 0) {
            return 0; 
        }
        long timeToRefill = (long) Math.ceil(missingTokens / refillRatePerSecond * 1000);
        return System.currentTimeMillis() + timeToRefill;
        }
}