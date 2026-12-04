// Parent class: every vehicle has a plate, a driver and a license status.
public abstract class Vehicle {
    private String plate;
    private String driver;
    private boolean licenseValid;

    public Vehicle(String plate, String driver, boolean licenseValid) {
        this.plate = plate;
        this.driver = driver;
        this.licenseValid = licenseValid;
    }

    public String getPlate() { return plate; }
    public String getDriver() { return driver; }
    public boolean isLicenseValid() { return licenseValid; }

    // Each child class gives its own type, weight (kg) and toll (Taka)
    public abstract String getType();
    public abstract double getWeight();
    public abstract int getToll();
}
