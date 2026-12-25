package uber.trip;

public enum TripStatus {

    REQUESTED("solicitado"),
    IN_PROGRESS("en curso"),
    COMPLETED("terminado"),
    CANCELLED("cancelado");

    private final String label;

    TripStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
