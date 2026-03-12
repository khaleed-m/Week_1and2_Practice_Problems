import java.util.*;

class PageViewEvent {
    String url;
    String userId;
    String source;

    public PageViewEvent(String url, String userId, String source) {
        this.url = url;
        this.userId = userId;
        this.source = source;
    }
}

class AnalyticsSystem {

    // Page → visit count
    private HashMap<String, Integer> pageViews = new HashMap<>();

    // Page → unique visitors
    private HashMap<String, Set<String>> uniqueVisitors = new HashMap<>();

    // Source → visit count
    private HashMap<String, Integer> trafficSources = new HashMap<>();


    // Process incoming event
    public void processEvent(PageViewEvent event) {

        // Update page views
        pageViews.put(
                event.url,
                pageViews.getOrDefault(event.url, 0) + 1
        );

        // Update unique visitors
        uniqueVisitors.putIfAbsent(event.url, new HashSet<>());
        uniqueVisitors.get(event.url).add(event.userId);

        // Update traffic sources
        trafficSources.put(
                event.source,
                trafficSources.getOrDefault(event.source, 0) + 1
        );
    }


    // Get Top 10 pages
    private List<Map.Entry<String, Integer>> getTopPages() {

        PriorityQueue<Map.Entry<String, Integer>> pq =
                new PriorityQueue<>(
                        (a, b) -> b.getValue() - a.getValue()
                );

        pq.addAll(pageViews.entrySet());

        List<Map.Entry<String, Integer>> top = new ArrayList<>();

        int count = 0;

        while (!pq.isEmpty() && count < 10) {
            top.add(pq.poll());
            count++;
        }

        return top;
    }


    // Display dashboard
    public void getDashboard() {

        System.out.println("\n===== REAL-TIME DASHBOARD =====");

        System.out.println("\nTop Pages:");

        List<Map.Entry<String, Integer>> topPages = getTopPages();

        int rank = 1;

        for (Map.Entry<String, Integer> entry : topPages) {

            String page = entry.getKey();
            int views = entry.getValue();
            int unique = uniqueVisitors.get(page).size();

            System.out.println(
                    rank + ". " + page +
                            " - " + views +
                            " views (" + unique + " unique)"
            );

            rank++;
        }


        System.out.println("\nTraffic Sources:");

        int totalTraffic = 0;

        for (int count : trafficSources.values()) {
            totalTraffic += count;
        }

        for (String source : trafficSources.keySet()) {

            int count = trafficSources.get(source);

            double percent =
                    (count * 100.0) / totalTraffic;

            System.out.println(
                    source + ": " +
                            String.format("%.1f", percent) + "%"
            );
        }
    }
}


public class RealTimeAnalyticsDashboard {

    public static void main(String[] args) throws InterruptedException {

        AnalyticsSystem system = new AnalyticsSystem();

        // Simulated events
        system.processEvent(new PageViewEvent("/article/breaking-news", "user_123", "google"));
        system.processEvent(new PageViewEvent("/article/breaking-news", "user_456", "facebook"));
        system.processEvent(new PageViewEvent("/article/breaking-news", "user_789", "google"));
        system.processEvent(new PageViewEvent("/sports/championship", "user_111", "direct"));
        system.processEvent(new PageViewEvent("/sports/championship", "user_222", "google"));
        system.processEvent(new PageViewEvent("/sports/championship", "user_333", "direct"));
        system.processEvent(new PageViewEvent("/tech/ai-future", "user_444", "google"));
        system.processEvent(new PageViewEvent("/tech/ai-future", "user_555", "facebook"));

        // Simulate dashboard refresh every 5 seconds
        system.getDashboard();
    }
}