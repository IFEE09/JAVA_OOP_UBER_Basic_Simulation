package uber.trip;

import java.math.BigDecimal;
import java.math.RoundingMode;
import uber.account.User;
import uber.car.Car;

/** Viaje de principio a fin. Solo avanza así: solicitado → en curso → terminado, o solicitado → cancelado. */
public class Trip {

    /** Parte del precio que recibe quien conduce. */
    private static final BigDecimal DRIVER_SHARE = new BigDecimal("0.75");

    private final int id;
    private final User user;
    private final Car car;
    private final Route route;
    private final BigDecimal price;
    private TripStatus status = TripStatus.REQUESTED;

    Trip(int id, User user, Car car, Route route) {
        this.id = id;
        this.user = user;
        this.car = car;
        this.route = route;
        this.price = car.getService().getFare().priceOf(route);
        car.occupy();
    }

    public void start() {
        advance(TripStatus.REQUESTED, TripStatus.IN_PROGRESS);
    }

    /** Cobra y libera el auto en el destino. Si el pago se rechaza, el viaje sigue en curso y se puede reintentar. */
    public void complete() {
        require(TripStatus.IN_PROGRESS);
        user.getPayment().pay(price);
        car.getDriver().earn(price.multiply(DRIVER_SHARE).setScale(2, RoundingMode.HALF_UP));
        status = TripStatus.COMPLETED;
        car.releaseAt(route.end());
    }

    public void cancel() {
        advance(TripStatus.REQUESTED, TripStatus.CANCELLED);
        car.releaseAt(car.getLocation());
    }

    private void advance(TripStatus from, TripStatus to) {
        require(from);
        status = to;
    }

    private void require(TripStatus expected) {
        if (status != expected) {
            throw new IllegalStateException("El viaje %d está %s, no %s".formatted(id, status, expected));
        }
    }

    public int getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Car getCar() {
        return car;
    }

    public Route getRoute() {
        return route;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public TripStatus getStatus() {
        return status;
    }
}
