package uber;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.YearMonth;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;
import uber.account.Driver;
import uber.account.User;
import uber.car.Car;
import uber.car.SeatMaterial;
import uber.car.ServiceType;
import uber.car.UberBlack;
import uber.car.UberPool;
import uber.car.UberSUV;
import uber.car.UberX;
import uber.payment.Card;
import uber.payment.Cash;
import uber.payment.PaymentRejectedException;
import uber.payment.Paypal;
import uber.trip.Dispatcher;
import uber.trip.Location;
import uber.trip.Route;
import uber.trip.Trip;

/** Una tarde de viajes en Mérida. Con la misma semilla, el resultado es siempre el mismo. */
public class Simulation {

    private static final int TRIPS_AT_ONCE = 3;
    private static final List<Location> PLACES = List.of(
            new Location("Plaza Grande", 20.9670, -89.6237),
            new Location("Paseo de Montejo", 20.9850, -89.6180),
            new Location("Gran Museo del Mundo Maya", 21.0378, -89.6286),
            new Location("Aeropuerto", 20.9370, -89.6577),
            new Location("Parque de las Américas", 20.9862, -89.6296),
            new Location("Altabrisa", 21.0188, -89.5830));

    private final RandomGenerator random;
    private final PrintStream out;
    private final List<Car> fleet;
    private final List<User> users;
    private final Dispatcher dispatcher;
    private final Deque<Trip> inProgress = new ArrayDeque<>();
    private int completed;
    private int withoutCar;
    private BigDecimal income = new BigDecimal("0.00");

    public Simulation(RandomGenerator random, Clock clock, PrintStream out) {
        this.random = random;
        this.out = out;
        this.fleet = List.of(
                new UberX("YUC-101", driver("Rosa Canul", "rosa"), "Nissan", "Versa", PLACES.get(0)),
                new UberX("YUC-102", driver("Luis Chan", "luis"), "Kia", "Rio", PLACES.get(3)),
                new UberPool("YUC-201", driver("Elena Ku", "elena"), "Chevrolet", "Aveo", PLACES.get(1)),
                new UberBlack("YUC-301", driver("Jorge May", "jorge"), "Audi", "A4", PLACES.get(2), SeatMaterial.LEATHER),
                new UberSUV("YUC-401", driver("Paty Dzul", "paty"), "Chevrolet", "Suburban", PLACES.get(5), SeatMaterial.VINYL));
        this.users = List.of(
                new User("Ana Pech", "ana@example.com", new Cash()),
                new User("Diego Uc", "diego@example.com",
                        new Card("4242 4242 4242 4242", YearMonth.now(clock).plusYears(2), new BigDecimal("1500"), clock)),
                new User("Sofía Tun", "sofia@example.com", new Paypal("sofia@example.com", new BigDecimal("150"))));
        this.dispatcher = new Dispatcher(fleet);
    }

    private static Driver driver(String name, String alias) {
        return new Driver(name, alias + "@example.com", "LIC-" + alias.toUpperCase());
    }

    public void run(int requests) {
        for (int i = 0; i < requests; i++) {
            if (inProgress.size() == TRIPS_AT_ONCE) {
                finish(inProgress.poll());
            }
            request();
        }
        while (!inProgress.isEmpty()) {
            finish(inProgress.poll());
        }
        printSummary();
    }

    private void request() {
        User user = pick(users);
        ServiceType service = pick(List.of(ServiceType.values()));
        int passengers = random.nextInt(1, 5);
        Location start = pick(PLACES);
        Location end = pick(PLACES.stream().filter(place -> !place.equals(start)).toList());

        Optional<Trip> requested = dispatcher.request(user, service, new Route(start, end), passengers);
        if (requested.isEmpty()) {
            withoutCar++;
            out.printf("—  %s pidió %s para %d: no hay auto libre%n", user, service, passengers);
            return;
        }
        Trip trip = requested.get();
        trip.start();
        inProgress.add(trip);
        out.printf("#%d %s pidió %s para %d: %s, %.1f km%n   Lo lleva %s en %s%n",
                trip.getId(), user, service, passengers, trip.getRoute(), trip.getRoute().distanceKm(),
                trip.getCar().getDriver(), trip.getCar());
    }

    private void finish(Trip trip) {
        User user = trip.getUser();
        try {
            trip.complete();
        } catch (PaymentRejectedException rejected) {
            out.printf("   %s: %s. Paga en efectivo%n", user, rejected.getMessage());
            user.setPayment(new Cash());
            trip.complete();
        }
        completed++;
        income = income.add(trip.getPrice());
        out.printf("#%d terminado: $%s con %s%n", trip.getId(), trip.getPrice(), user.getPayment());
    }

    private void printSummary() {
        out.printf("%nViajes terminados: %d · Sin auto: %d · Total cobrado: $%s%n", completed, withoutCar, income);
        out.println("Ganancias por conductor (75 %):");
        fleet.forEach(car -> out.printf("  %-11s %-9s $%s%n", car.getDriver(), car.getService(), car.getDriver().getEarnings()));
    }

    private <T> T pick(List<T> options) {
        return options.get(random.nextInt(options.size()));
    }
}
