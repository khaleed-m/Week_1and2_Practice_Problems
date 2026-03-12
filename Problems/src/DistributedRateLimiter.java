import java.util.*;

class TokenBucket {

    int maxTokens;
    int tokens;
    double refillRate; // tokens per second
    long lastRefillTime;

    public TokenBucket(int maxTokens, double refillRate) {
        this.maxTokens = maxTokens;
        this.tokens = maxTokens;
        this.refillRate = refillRate;
        this.lastRefillTime = System.currentTimeMillis();
    }

    // Refill tokens based on elapsed time
    private void refill() {

        long now = System.currentTimeMillis();

        double seconds = (now - lastRefillTime) / 1000.0;

        int tokensToAdd = (int) (seconds * refillRate);

        if (tokensToAdd > 0) {

            tokens = Math.min(maxTokens, tokens + tokensToAdd);

            lastRefillTime = now;
        }
    }

    // Try to consume token
    public synchronized boolean allowRequest() {

        refill();

        if (tokens > 0) {
            tokens--;
            return true;
        }

        return false;
    }

    public int getRemainingTokens() {
        return tokens;
    }
}


class RateLimiter {

    // clientId → TokenBucket
    private HashMap<String, TokenBucket> clientBuckets = new HashMap<>();

    private static final int MAX_REQUESTS = 1000;
    private static final double REFILL_RATE = 1000.0 / 3600.0; // tokens per second


    public synchronized String checkRateLimit(String clientId) {

        clientBuckets.putIfAbsent(
                clientId,
                new TokenBucket(MAX_REQUESTS, REFILL_RATE)
        );

        TokenBucket bucket = clientBuckets.get(clientId);

        boolean allowed = bucket.allowRequest();

        if (allowed) {

            return "Allowed (" +
                    bucket.getRemainingTokens() +
                    " requests remaining)";
        }

        return "Denied (0 requests remaining, retry later)";
    }


    public void getRateLimitStatus(String clientId) {

        TokenBucket bucket = clientBuckets.get(clientId);

        if (bucket == null) {
            System.out.println("Client not found");
            return;
        }

        int used = MAX_REQUESTS - bucket.getRemainingTokens();

        System.out.println(
                "Status → used: " + used +
                        ", limit: " + MAX_REQUESTS
        );
    }
}


public class DistributedRateLimiter {

    public static void main(String[] args) {

        RateLimiter limiter = new RateLimiter();

        String client = "abc123";

        // Simulate API requests
        for (int i = 0; i < 5; i++) {

            System.out.println(
                    limiter.checkRateLimit(client)
            );
        }

        limiter.getRateLimitStatus(client);
    }
}