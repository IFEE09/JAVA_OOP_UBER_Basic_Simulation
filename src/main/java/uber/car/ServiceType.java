package uber.car;

/** Servicios que se pueden pedir, con su tarifa. */
public enum ServiceType {

    UBER_X("UberX", new Fare("12.00", "6.50", "1.60", "35.00")),
    UBER_POOL("UberPool", new Fare("8.00", "4.50", "1.10", "25.00")),
    UBER_BLACK("UberBlack", new Fare("30.00", "14.00", "3.20", "90.00")),
    UBER_SUV("UberSUV", new Fare("35.00", "16.50", "3.80", "110.00"));

    private final String label;
    private final Fare fare;

    ServiceType(String label, Fare fare) {
        this.label = label;
        this.fare = fare;
    }

    public Fare getFare() {
        return fare;
    }

    @Override
    public String toString() {
        return label;
    }
}
