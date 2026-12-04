// The officer who checks license, duplicate plate and weight, then boards the vehicle.
public class Authority {
    public String board(Vehicle v, Ferry ferry) {
        if (!v.isLicenseValid()) {
            return "REJECTED: " + v.getPlate() + " - driver has no valid license.";
        }
        if (ferry.hasPlate(v.getPlate())) {
            return "REJECTED: " + v.getPlate() + " - this vehicle is already on the ferry.";
        }
        if (!ferry.canCarry(v)) {
            return "REJECTED: " + v.getPlate() + " - ferry weight limit exceeded.";
        }
        ferry.add(v);
        return "BOARDED: " + v.getType() + " " + v.getPlate()
                + " (toll " + v.getToll() + " Tk)";
    }
}
