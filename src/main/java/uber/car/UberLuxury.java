package uber.car;

import java.util.Objects;
import java.util.Set;
import uber.account.Driver;
import uber.trip.Location;

/** Autos de lujo: solo ciertas marcas y con un material de asientos definido. */
public abstract class UberLuxury extends Car {

    private final SeatMaterial seatMaterial;

    protected UberLuxury(String plate, Driver driver, String brand, String model, Location location,
                         SeatMaterial seatMaterial, Set<String> acceptedBrands) {
        super(plate, driver, brand, model, location);
        this.seatMaterial = Objects.requireNonNull(seatMaterial, "Falta el material de los asientos");
        if (!acceptedBrands.contains(brand)) {
            throw new IllegalArgumentException("La marca " + brand + " no se acepta en este servicio");
        }
    }

    public SeatMaterial getSeatMaterial() {
        return seatMaterial;
    }
}
