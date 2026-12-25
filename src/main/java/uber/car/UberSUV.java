package uber.car;

import java.util.Set;
import uber.account.Driver;
import uber.trip.Location;

/** Camioneta de lujo, hasta 7 pasajeros. */
public class UberSUV extends UberLuxury {

    private static final Set<String> BRANDS = Set.of("Cadillac", "Chevrolet", "GMC", "Lincoln");

    public UberSUV(String plate, Driver driver, String brand, String model, Location location,
                   SeatMaterial seatMaterial) {
        super(plate, driver, brand, model, location, seatMaterial, BRANDS);
    }

    @Override
    public ServiceType getService() {
        return ServiceType.UBER_SUV;
    }

    @Override
    public int getCapacity() {
        return 7;
    }
}
