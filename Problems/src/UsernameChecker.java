import java.util.*;

public class UsernameChecker {

    // Map to store username -> userId
    private HashMap<String, Integer> usernameMap = new HashMap<>();

    // Map to track attempt frequency
    private HashMap<String, Integer> attemptFrequency = new HashMap<>();

    // Method to register a user
    public void registerUser(String username, int userId) {
        usernameMap.put(username, userId);
    }

    // Check if username is available
    public boolean checkAvailability(String username) {

        // Update attempt count
        attemptFrequency.put(username,
                attemptFrequency.getOrDefault(username, 0) + 1);

        // Return availability
        return !usernameMap.containsKey(username);
    }

    // Suggest alternative usernames
    public List<String> suggestAlternatives(String username) {

        List<String> suggestions = new ArrayList<>();

        // Append numbers
        for (int i = 1; i <= 5; i++) {
            String suggestion = username + i;

            if (!usernameMap.containsKey(suggestion)) {
                suggestions.add(suggestion);
            }
        }

        // Replace underscore with dot
        if (username.contains("_")) {
            String alt = username.replace("_", ".");
            if (!usernameMap.containsKey(alt)) {
                suggestions.add(alt);
            }
        }

        return suggestions;
    }

    // Get most attempted username
    public String getMostAttempted() {

        String mostAttempted = "";
        int maxAttempts = 0;

        for (Map.Entry<String, Integer> entry : attemptFrequency.entrySet()) {

            if (entry.getValue() > maxAttempts) {
                maxAttempts = entry.getValue();
                mostAttempted = entry.getKey();
            }
        }

        return mostAttempted + " (" + maxAttempts + " attempts)";
    }

    public static void main(String[] args) {

        UsernameChecker checker = new UsernameChecker();

        // Register some users
        checker.registerUser("john_doe", 101);
        checker.registerUser("alex99", 102);
        checker.registerUser("emma_22", 103);

        // Check username availability
        System.out.println("Check john_doe: " + checker.checkAvailability("john_doe"));
        System.out.println("Check jane_smith: " + checker.checkAvailability("jane_smith"));

        // Suggestions for taken username
        System.out.println("\nSuggestions for john_doe:");
        List<String> suggestions = checker.suggestAlternatives("john_doe");

        for (String s : suggestions) {
            System.out.println(s);
        }

        // Simulate multiple attempts
        checker.checkAvailability("admin");
        checker.checkAvailability("admin");
        checker.checkAvailability("admin");
        checker.checkAvailability("admin");
        checker.checkAvailability("admin");

        checker.checkAvailability("guest");
        checker.checkAvailability("guest");

        // Most attempted username
        System.out.println("\nMost Attempted Username:");
        System.out.println(checker.getMostAttempted());
    }
}