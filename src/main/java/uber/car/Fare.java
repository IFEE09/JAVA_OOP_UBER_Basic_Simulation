package uber.car;

import java.math.BigDecimal;
import java.math.RoundingMode;
import uber.trip.Route;

/** Tarifa en pesos: banderazo + distancia + tiempo, con un cobro mínimo. */
public record Fare(BigDecimal base, BigDecimal perKm, BigDecimal perMinute, BigDecimal minimum) {

    public Fare(String base, String perKm, String perMinute, String minimum) {
        this(new BigDecimal(base), new BigDecimal(perKm), new BigDecimal(perMinute), new BigDecimal(minimum));
    }

    public BigDecimal priceOf(Route route) {
        BigDecimal price = base
                .add(perKm.multiply(BigDecimal.valueOf(route.distanceKm())))
                .add(perMinute.multiply(BigDecimal.valueOf(route.minutes())));
        return price.max(minimum).setScale(2, RoundingMode.HALF_UP);
    }
}
