package uber.trip;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import uber.account.User;
import uber.car.Car;
import uber.car.ServiceType;

/** Asigna a cada solicitud el auto libre más cercano del servicio pedido. */
public class Dispatcher {

    private final List<Car> fleet;
    private int lastId;

    public Dispatcher(List<? extends Car> fleet) {
        this.fleet = List.copyOf(fleet);
    }

    /** Devuelve el viaje, o vacío si ningún auto puede tomarlo. */
    public Optional<Trip> request(User user, ServiceType service, Route route, int passengers) {
        if (passengers < 1) {
            throw new IllegalArgumentException("Debe viajar al menos una persona");
        }
        return fleet.stream()
                .filter(car -> car.getService() == service && car.canTake(passengers))
                .min(Comparator.comparingDouble(car -> car.getLocation().distanceTo(route.start())))
                .map(car -> new Trip(++lastId, user, car, route));
    }
}
