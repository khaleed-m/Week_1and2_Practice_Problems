import java.util.*;

class DNSEntry {
    String domain;
    String ipAddress;
    long expiryTime;

    public DNSEntry(String domain, String ipAddress, long ttlSeconds) {
        this.domain = domain;
        this.ipAddress = ipAddress;
        this.expiryTime = System.currentTimeMillis() + (ttlSeconds * 1000);
    }

    public boolean isExpired() {
        return System.currentTimeMillis() > expiryTime;
    }
}

class DNSCache {

    private int capacity;
    private LinkedHashMap<String, DNSEntry> cache;

    private int hits = 0;
    private int misses = 0;

    public DNSCache(int capacity) {

        this.capacity = capacity;

        // accessOrder=true enables LRU behavior
        cache = new LinkedHashMap<String, DNSEntry>(capacity, 0.75f, true) {
            protected boolean removeEldestEntry(Map.Entry<String, DNSEntry> eldest) {
                return size() > DNSCache.this.capacity;
            }
        };

        startCleanupThread();
    }

    // Resolve domain
    public synchronized String resolve(String domain) {

        long start = System.nanoTime();

        if (cache.containsKey(domain)) {

            DNSEntry entry = cache.get(domain);

            if (!entry.isExpired()) {
                hits++;

                long time = (System.nanoTime() - start) / 1000000;

                System.out.println("Cache HIT → " + entry.ipAddress +
                        " (" + time + " ms)");

                return entry.ipAddress;
            } else {
                System.out.println("Cache EXPIRED for " + domain);
                cache.remove(domain);
            }
        }

        misses++;

        // Simulate upstream DNS lookup
        String ip = queryUpstreamDNS(domain);

        // Store with TTL (example 5 seconds)
        cache.put(domain, new DNSEntry(domain, ip, 5));

        System.out.println("Cache MISS → Query upstream → " + ip);

        return ip;
    }

    // Simulated upstream DNS lookup
    private String queryUpstreamDNS(String domain) {

        Random r = new Random();

        return "172.217.14." + (100 + r.nextInt(100));
    }

    // Background thread to remove expired entries
    private void startCleanupThread() {

        Thread cleaner = new Thread(() -> {

            while (true) {

                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {}

                synchronized (this) {

                    Iterator<Map.Entry<String, DNSEntry>> it = cache.entrySet().iterator();

                    while (it.hasNext()) {

                        Map.Entry<String, DNSEntry> entry = it.next();

                        if (entry.getValue().isExpired()) {
                            it.remove();
                        }
                    }
                }
            }
        });

        cleaner.setDaemon(true);
        cleaner.start();
    }

    // Cache statistics
    public void getCacheStats() {

        int total = hits + misses;

        double hitRate = total == 0 ? 0 : (hits * 100.0 / total);

        System.out.println("\nCache Statistics:");
        System.out.println("Hits: " + hits);
        System.out.println("Misses: " + misses);
        System.out.println("Hit Rate: " + hitRate + "%");
    }
}

public class DNSCacheSystem {

    public static void main(String[] args) throws InterruptedException {

        DNSCache cache = new DNSCache(3);

        // First lookup
        cache.resolve("google.com");

        Thread.sleep(500);

        // Second lookup (should hit cache)
        cache.resolve("google.com");

        Thread.sleep(6000); // wait for TTL to expire

        // Expired lookup
        cache.resolve("google.com");

        cache.resolve("openai.com");
        cache.resolve("github.com");
        cache.resolve("stackoverflow.com"); // triggers LRU eviction

        cache.getCacheStats();
    }
}