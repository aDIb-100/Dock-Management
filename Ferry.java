import java.util.ArrayList;

public class Ferry {
    private double maxWeight;
    private double currentWeight = 0;
    private int totalToll = 0;
    private ArrayList<Vehicle> vehicles = new ArrayList<>();

    public Ferry(double maxWeight) { this.maxWeight = maxWeight; }

    public boolean canCarry(Vehicle v) {
        return currentWeight + v.getWeight() <= maxWeight;
    }

    // true if a vehicle with this plate is already on the ferry
    public boolean hasPlate(String plate) {
        for (Vehicle v : vehicles) {
            if (v.getPlate().equalsIgnoreCase(plate)) return true;
        }
        return false;
    }

    public void add(Vehicle v) {
        vehicles.add(v);
        currentWeight += v.getWeight();
        totalToll += v.getToll();
    }

    public void remove(Vehicle v) {
        if (vehicles.remove(v)) {
            currentWeight -= v.getWeight();
            totalToll -= v.getToll();
        }
    }

    public void reset() {
        vehicles.clear();
        currentWeight = 0;
        totalToll = 0;
    }

    public ArrayList<Vehicle> getVehicles() { return vehicles; }
    public double getMaxWeight() { return maxWeight; }
    public double getCurrentWeight() { return currentWeight; }
    public int getTotalToll() { return totalToll; }
    public int getVehicleCount() { return vehicles.size(); }
}
