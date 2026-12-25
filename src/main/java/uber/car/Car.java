package uber.car;

import java.util.Objects;
import uber.Validate;
import uber.account.Driver;
import uber.trip.Location;

/** Base de todos los autos: identidad, conductor, ubicación y disponibilidad. */
public abstract class Car {

    private final String plate;
    private final Driver driver;
    private final String brand;
    private final String model;
    private Location location;
    private boolean available = true;

    protected Car(String plate, Driver driver, String brand, String model, Location location) {
        this.plate = Validate.text(plate, "la placa");
        this.driver = Objects.requireNonNull(driver, "Falta el conductor");
        this.brand = Validate.text(brand, "la marca");
        this.model = Validate.text(model, "el modelo");
        this.location = Objects.requireNonNull(location, "Falta la ubicación");
    }

    /** Servicio que presta este auto. */
    public abstract ServiceType getService();

    /** Pasajeros que caben, sin contar a quien conduce. */
    public abstract int getCapacity();

    public boolean canTake(int passengers) {
        return available && passengers >= 1 && passengers <= getCapacity();
    }

    /** Aparta el auto para un viaje. */
    public void occupy() {
        if (!available) {
            throw new IllegalStateException("El auto " + plate + " ya está en un viaje");
        }
        available = false;
    }

    /** Libera el auto en el lugar donde quedó. */
    public void releaseAt(Location newLocation) {
        location = Objects.requireNonNull(newLocation);
        available = true;
    }

    public String getPlate() {
        return plate;
    }

    public Driver getDriver() {
        return driver;
    }

    public Location getLocation() {
        return location;
    }

    public boolean isAvailable() {
        return available;
    }

    @Override
    public String toString() {
        return "%s %s (%s)".formatted(brand, model, plate);
    }
}
