package uber.car;

import uber.account.Driver;
import uber.trip.Location;

/** Autos de uso diario, sin requisitos de marca. */
public abstract class UberNormal extends Car {

    protected UberNormal(String plate, Driver driver, String brand, String model, Location location) {
        super(plate, driver, brand, model, location);
    }
}
