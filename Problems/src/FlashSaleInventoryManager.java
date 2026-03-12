import java.util.*;

public class FlashSaleInventoryManager {

    // productId -> stock count
    private HashMap<String, Integer> stockMap = new HashMap<>();

    // productId -> waiting list (FIFO)
    private HashMap<String, LinkedHashMap<Integer, Integer>> waitingList = new HashMap<>();

    // Add product with stock
    public void addProduct(String productId, int stock) {
        stockMap.put(productId, stock);
        waitingList.put(productId, new LinkedHashMap<>());
    }

    // Check stock availability
    public synchronized int checkStock(String productId) {
        return stockMap.getOrDefault(productId, 0);
    }

    // Purchase item
    public synchronized String purchaseItem(String productId, int userId) {

        int stock = stockMap.getOrDefault(productId, 0);

        if (stock > 0) {
            stock--;
            stockMap.put(productId, stock);

            return "Success for User " + userId +
                    ", " + stock + " units remaining";
        }

        // Add to waiting list
        LinkedHashMap<Integer, Integer> queue = waitingList.get(productId);
        int position = queue.size() + 1;
        queue.put(userId, position);

        return "User " + userId +
                " added to waiting list, position #" + position;
    }

    // View waiting list
    public void showWaitingList(String productId) {

        LinkedHashMap<Integer, Integer> queue = waitingList.get(productId);

        System.out.println("Waiting List:");

        for (Map.Entry<Integer, Integer> entry : queue.entrySet()) {
            System.out.println(
                    "User " + entry.getKey() +
                            " -> Position " + entry.getValue()
            );
        }
    }

    public static void main(String[] args) {

        FlashSaleInventoryManager manager = new FlashSaleInventoryManager();

        // Add product with limited stock
        manager.addProduct("IPHONE15_256GB", 3);

        // Check stock
        System.out.println("Stock Available: " +
                manager.checkStock("IPHONE15_256GB"));

        // Simulate purchases
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 12345));
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 67890));
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 11111));
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 22222));
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 33333));

        // Display waiting list
        manager.showWaitingList("IPHONE15_256GB");
    }
}