package uber.car;

import uber.account.Driver;
import uber.trip.Location;

/** Servicio económico compartido: máximo 2 pasajeros por solicitud. */
public class UberPool extends UberNormal {

    public UberPool(String plate, Driver driver, String brand, String model, Location location) {
        super(plate, driver, brand, model, location);
    }

    @Override
    public ServiceType getService() {
        return ServiceType.UBER_POOL;
    }

    @Override
    public int getCapacity() {
        return 2;
    }
}
