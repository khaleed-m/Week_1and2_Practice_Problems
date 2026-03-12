import java.util.*;

class TrieNode {

    Map<Character, TrieNode> children = new HashMap<>();
    Map<String, Integer> queryFrequency = new HashMap<>();
}

class SearchAutocomplete {

    private TrieNode root = new TrieNode();
    private HashMap<String, Integer> globalFrequency = new HashMap<>();

    // Insert query
    public void addQuery(String query, int frequency) {

        globalFrequency.put(query, frequency);

        TrieNode node = root;

        for (char c : query.toCharArray()) {

            node.children.putIfAbsent(c, new TrieNode());
            node = node.children.get(c);

            node.queryFrequency.put(query, frequency);
        }
    }

    // Update frequency
    public void updateFrequency(String query) {

        int newFreq = globalFrequency.getOrDefault(query, 0) + 1;

        addQuery(query, newFreq);

        System.out.println(query + " → Frequency: " + newFreq);
    }

    // Search prefix
    public List<String> search(String prefix) {

        TrieNode node = root;

        for (char c : prefix.toCharArray()) {

            if (!node.children.containsKey(c)) {
                return new ArrayList<>();
            }

            node = node.children.get(c);
        }

        PriorityQueue<Map.Entry<String, Integer>> pq =
                new PriorityQueue<>((a, b) -> b.getValue() - a.getValue());

        pq.addAll(node.queryFrequency.entrySet());

        List<String> results = new ArrayList<>();

        int count = 0;

        while (!pq.isEmpty() && count < 10) {

            Map.Entry<String, Integer> entry = pq.poll();
            results.add(entry.getKey() + " (" + entry.getValue() + " searches)");
            count++;
        }

        return results;
    }
}

public class AutocompleteSystem {

    public static void main(String[] args) {

        SearchAutocomplete system = new SearchAutocomplete();

        system.addQuery("java tutorial", 1234567);
        system.addQuery("javascript", 987654);
        system.addQuery("java download", 456789);
        system.addQuery("java 21 features", 20000);
        system.addQuery("java streams", 15000);

        System.out.println("Search results for 'jav':");

        List<String> results = system.search("jav");

        int rank = 1;

        for (String r : results) {
            System.out.println(rank + ". " + r);
            rank++;
        }

        System.out.println("\nUpdating search frequency:");

        system.updateFrequency("java 21 features");
        system.updateFrequency("java 21 features");
        system.updateFrequency("java 21 features");
    }
}