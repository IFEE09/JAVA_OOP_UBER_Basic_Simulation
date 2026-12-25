package uber.trip;

import uber.Validate;

/** Punto con nombre y coordenadas. */
public record Location(String name, double latitude, double longitude) {

    private static final double EARTH_RADIUS_KM = 6371;

    public Location {
        name = Validate.text(name, "el nombre del lugar");
        if (!(Math.abs(latitude) <= 90 && Math.abs(longitude) <= 180)) {
            throw new IllegalArgumentException("Coordenadas inválidas");
        }
    }

    /** Distancia en línea recta, con la fórmula del haversine. */
    public double distanceTo(Location other) {
        double dLat = Math.toRadians(other.latitude - latitude);
        double dLon = Math.toRadians(other.longitude - longitude);
        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(latitude)) * Math.cos(Math.toRadians(other.latitude))
                * Math.pow(Math.sin(dLon / 2), 2);
        return 2 * EARTH_RADIUS_KM * Math.asin(Math.sqrt(a));
    }

    @Override
    public String toString() {
        return name;
    }
}
