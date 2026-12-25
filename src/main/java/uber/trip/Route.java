package uber.trip;

import java.util.Objects;

/** Recorrido entre dos puntos. */
public record Route(Location start, Location end) {

    /** Las calles no van en línea recta: se suma un 30 % a la distancia. */
    private static final double STREET_FACTOR = 1.3;
    private static final double AVERAGE_SPEED_KMH = 28;

    public Route {
        Objects.requireNonNull(start, "Falta el origen");
        Objects.requireNonNull(end, "Falta el destino");
        if (start.equals(end)) {
            throw new IllegalArgumentException("El origen y el destino son el mismo lugar");
        }
    }

    public double distanceKm() {
        return start.distanceTo(end) * STREET_FACTOR;
    }

    public double minutes() {
        return distanceKm() / AVERAGE_SPEED_KMH * 60;
    }

    @Override
    public String toString() {
        return start + " → " + end;
    }
}
