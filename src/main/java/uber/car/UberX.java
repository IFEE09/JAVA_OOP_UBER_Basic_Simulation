package uber.car;

import uber.account.Driver;
import uber.trip.Location;

/** Servicio estándar, hasta 4 pasajeros. */
public class UberX extends UberNormal {

    public UberX(String plate, Driver driver, String brand, String model, Location location) {
        super(plate, driver, brand, model, location);
    }

    @Override
    public ServiceType getService() {
        return ServiceType.UBER_X;
    }

    @Override
    public int getCapacity() {
        return 4;
    }
}
