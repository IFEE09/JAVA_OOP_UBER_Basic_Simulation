package uber.car;

import java.util.Set;
import uber.account.Driver;
import uber.trip.Location;

/** Sedán de lujo, hasta 4 pasajeros. */
public class UberBlack extends UberLuxury {

    private static final Set<String> BRANDS = Set.of("Audi", "BMW", "Mercedes-Benz", "Lexus");

    public UberBlack(String plate, Driver driver, String brand, String model, Location location,
                     SeatMaterial seatMaterial) {
        super(plate, driver, brand, model, location, seatMaterial, BRANDS);
    }

    @Override
    public ServiceType getService() {
        return ServiceType.UBER_BLACK;
    }

    @Override
    public int getCapacity() {
        return 4;
    }
}
