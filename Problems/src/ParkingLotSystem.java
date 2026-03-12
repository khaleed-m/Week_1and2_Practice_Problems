import java.util.*;

class ParkingSpot {

    String licensePlate;
    long entryTime;
    boolean occupied;

    public ParkingSpot() {
        this.licensePlate = null;
        this.occupied = false;
    }
}

class ParkingLot {

    private ParkingSpot[] spots;
    private int capacity;
    private int occupiedCount = 0;

    private int totalProbes = 0;
    private int totalParks = 0;

    public ParkingLot(int capacity) {

        this.capacity = capacity;
        spots = new ParkingSpot[capacity];

        for (int i = 0; i < capacity; i++) {
            spots[i] = new ParkingSpot();
        }
    }

    // Hash function
    private int hash(String plate) {
        return Math.abs(plate.hashCode()) % capacity;
    }

    // Park vehicle
    public void parkVehicle(String plate) {

        int index = hash(plate);
        int probes = 0;

        while (spots[index].occupied) {

            index = (index + 1) % capacity; // Linear probing
            probes++;
        }

        spots[index].occupied = true;
        spots[index].licensePlate = plate;
        spots[index].entryTime = System.currentTimeMillis();

        occupiedCount++;

        totalProbes += probes;
        totalParks++;

        System.out.println(
                "parkVehicle(\"" + plate + "\") → Assigned spot #" +
                        index + " (" + probes + " probes)"
        );
    }

    // Exit vehicle
    public void exitVehicle(String plate) {

        int index = hash(plate);
        int probes = 0;

        while (spots[index].occupied) {

            if (spots[index].licensePlate.equals(plate)) {

                long exitTime = System.currentTimeMillis();
                long durationMillis = exitTime - spots[index].entryTime;

                double hours = durationMillis / (1000.0 * 60 * 60);

                double fee = Math.ceil(hours * 5); // $5 per hour

                spots[index].occupied = false;
                spots[index].licensePlate = null;

                occupiedCount--;

                System.out.println(
                        "exitVehicle(\"" + plate + "\") → Spot #" + index +
                                " freed, Duration: " +
                                String.format("%.2f", hours) +
                                "h, Fee: $" + fee
                );

                return;
            }

            index = (index + 1) % capacity;
            probes++;

            if (probes >= capacity) break;
        }

        System.out.println("Vehicle not found");
    }

    // Find nearest free spot
    public int findNearestSpot() {

        for (int i = 0; i < capacity; i++) {

            if (!spots[i].occupied) {
                return i;
            }
        }

        return -1;
    }

    // Statistics
    public void getStatistics() {

        double occupancy = (occupiedCount * 100.0) / capacity;

        double avgProbes =
                totalParks == 0 ? 0 : (double) totalProbes / totalParks;

        System.out.println("\nParking Statistics:");
        System.out.println("Occupancy: " +
                String.format("%.2f", occupancy) + "%");

        System.out.println("Avg Probes: " +
                String.format("%.2f", avgProbes));
    }
}

public class ParkingLotSystem {

    public static void main(String[] args) throws InterruptedException {

        ParkingLot lot = new ParkingLot(500);

        lot.parkVehicle("ABC-1234");
        lot.parkVehicle("ABC-1235");
        lot.parkVehicle("XYZ-9999");

        Thread.sleep(2000);

        lot.exitVehicle("ABC-1234");

        System.out.println("Nearest Free Spot: " + lot.findNearestSpot());

        lot.getStatistics();
    }
}