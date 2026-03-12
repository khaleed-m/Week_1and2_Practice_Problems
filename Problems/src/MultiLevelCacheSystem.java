import java.util.*;

class Video {
    String videoId;
    String data;

    public Video(String videoId, String data) {
        this.videoId = videoId;
        this.data = data;
    }
}

class LRUCache<K, V> extends LinkedHashMap<K, V> {

    private int capacity;

    public LRUCache(int capacity) {
        super(capacity, 0.75f, true); // access-order
        this.capacity = capacity;
    }

    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return size() > capacity;
    }
}

class MultiLevelCache {

    // L1: Memory cache (10k)
    private LRUCache<String, Video> l1Cache;

    // L2: SSD cache (100k simulated)
    private HashMap<String, Video> l2Cache;

    // L3: Database
    private HashMap<String, Video> database;

    // Access tracking
    private HashMap<String, Integer> accessCount;

    // Statistics
    private int l1Hits = 0;
    private int l2Hits = 0;
    private int l3Hits = 0;

    public MultiLevelCache() {

        l1Cache = new LRUCache<>(10000);
        l2Cache = new HashMap<>();
        database = new HashMap<>();
        accessCount = new HashMap<>();

        // Preload database
        for (int i = 1; i <= 200000; i++) {
            String id = "video_" + i;
            database.put(id, new Video(id, "VideoData_" + i));
        }
    }

    public Video getVideo(String videoId) {

        long start = System.nanoTime();

        // L1 Cache
        if (l1Cache.containsKey(videoId)) {

            l1Hits++;
            System.out.println("L1 Cache HIT (0.5ms)");

            incrementAccess(videoId);

            return l1Cache.get(videoId);
        }

        System.out.println("L1 Cache MISS");

        // L2 Cache
        if (l2Cache.containsKey(videoId)) {

            l2Hits++;
            System.out.println("L2 Cache HIT (5ms)");

            Video v = l2Cache.get(videoId);

            promoteToL1(videoId, v);

            incrementAccess(videoId);

            return v;
        }

        System.out.println("L2 Cache MISS");

        // L3 Database
        if (database.containsKey(videoId)) {

            l3Hits++;
            System.out.println("L3 Database HIT (150ms)");

            Video v = database.get(videoId);

            l2Cache.put(videoId, v);

            incrementAccess(videoId);

            return v;
        }

        return null;
    }

    private void promoteToL1(String videoId, Video video) {

        l1Cache.put(videoId, video);

        System.out.println("Promoted to L1 Cache");
    }

    private void incrementAccess(String videoId) {

        accessCount.put(videoId,
                accessCount.getOrDefault(videoId, 0) + 1);
    }

    public void updateVideo(String videoId, String newData) {

        Video updated = new Video(videoId, newData);

        database.put(videoId, updated);

        l1Cache.remove(videoId);
        l2Cache.remove(videoId);

        System.out.println("Cache invalidated for " + videoId);
    }

    public void getStatistics() {

        int total = l1Hits + l2Hits + l3Hits;

        double l1Rate = (l1Hits * 100.0) / total;
        double l2Rate = (l2Hits * 100.0) / total;
        double l3Rate = (l3Hits * 100.0) / total;

        System.out.println("\nCache Statistics");

        System.out.println("L1 Hit Rate: " + String.format("%.2f", l1Rate) + "%");
        System.out.println("L2 Hit Rate: " + String.format("%.2f", l2Rate) + "%");
        System.out.println("L3 Hit Rate: " + String.format("%.2f", l3Rate) + "%");

        System.out.println("Total Requests: " + total);
    }
}

public class MultiLevelCacheSystem {

    public static void main(String[] args) {

        MultiLevelCache cache = new MultiLevelCache();

        System.out.println("\nRequest 1:");
        cache.getVideo("video_123");

        System.out.println("\nRequest 2:");
        cache.getVideo("video_123");

        System.out.println("\nRequest 3:");
        cache.getVideo("video_999");

        cache.getStatistics();
    }
}