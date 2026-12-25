package uber;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.junit.jupiter.api.Test;
import uber.account.Driver;
import uber.account.User;
import uber.car.Car;
import uber.car.Fare;
import uber.car.ServiceType;
import uber.car.UberPool;
import uber.car.UberX;
import uber.payment.Cash;
import uber.payment.PaymentRejectedException;
import uber.payment.Paypal;
import uber.trip.Dispatcher;
import uber.trip.Location;
import uber.trip.Route;
import uber.trip.Trip;
import uber.trip.TripStatus;

class TripTest {

    private final Location center = new Location("Centro", 20.9670, -89.6237);
    private final Location montejo = new Location("Montejo", 20.9850, -89.6180);
    private final Location airport = new Location("Aeropuerto", 20.9370, -89.6577);
    private final Route route = new Route(center, airport);
    private final Car near = new UberX("CERCA", new Driver("Rosa", "rosa@example.com", "L1"), "Kia", "Rio", montejo);
    private final Car far = new UberX("LEJOS", new Driver("Luis", "luis@example.com", "L2"), "Kia", "Rio", airport);
    private final Car pool = new UberPool("POOL", new Driver("Elena", "elena@example.com", "L3"), "Kia", "Rio", center);
    private final Dispatcher dispatcher = new Dispatcher(List.of(far, near, pool));
    private final User user = new User("Ana", "ana@example.com", new Cash());

    private Trip request() {
        return dispatcher.request(user, ServiceType.UBER_X, route, 1).orElseThrow();
    }

    @Test
    void calculaDistanciaConocida() {
        assertEquals(4.86, center.distanceTo(airport), 0.05);
        assertEquals(center.distanceTo(airport), airport.distanceTo(center), 1e-9);
        assertThrows(IllegalArgumentException.class, () -> new Route(center, center));
        assertThrows(IllegalArgumentException.class, () -> new Location("Nada", Double.NaN, 0));
    }

    @Test
    void laTarifaSumaDistanciaYTiempoYRespetaElMinimo() {
        Fare perKm = new Fare("10", "2", "0", "5");
        BigDecimal expected = BigDecimal.valueOf(10 + 2 * route.distanceKm()).setScale(2, RoundingMode.HALF_UP);
        assertEquals(expected, perKm.priceOf(route));
        assertEquals(new BigDecimal("500.00"), new Fare("10", "2", "0", "500").priceOf(route));
    }

    @Test
    void asignaElAutoLibreMasCercanoDelServicio() {
        assertSame(near, request().getCar());
        assertSame(far, request().getCar());
        assertTrue(dispatcher.request(user, ServiceType.UBER_X, route, 1).isEmpty());
    }

    @Test
    void sinCupoOSinServicioNoHayViaje() {
        assertTrue(dispatcher.request(user, ServiceType.UBER_POOL, route, 3).isEmpty());
        assertTrue(dispatcher.request(user, ServiceType.UBER_BLACK, route, 1).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> dispatcher.request(user, ServiceType.UBER_X, route, 0));
    }

    @Test
    void alTerminarCobraPagaAlConductorYMueveElAuto() {
        Trip trip = request();
        trip.start();
        trip.complete();
        assertEquals(TripStatus.COMPLETED, trip.getStatus());
        assertEquals(airport, near.getLocation());
        assertTrue(near.isAvailable());
        assertEquals(0.75, near.getDriver().getEarnings().doubleValue() / trip.getPrice().doubleValue(), 0.001);
    }

    @Test
    void alCancelarElAutoQuedaLibreDondeEstaba() {
        Trip trip = request();
        trip.cancel();
        assertTrue(near.isAvailable());
        assertEquals(montejo, near.getLocation());
        assertThrows(IllegalStateException.class, trip::start);
    }

    @Test
    void noSePuedeSaltarEstados() {
        Trip trip = request();
        assertThrows(IllegalStateException.class, trip::complete);
        trip.start();
        assertThrows(IllegalStateException.class, trip::cancel);
        trip.complete();
        assertThrows(IllegalStateException.class, trip::complete);
    }

    @Test
    void siElPagoFallaElViajeSigueYSePuedeReintentar() {
        user.setPayment(new Paypal("ana@example.com", BigDecimal.ONE));
        Trip trip = request();
        trip.start();
        assertThrows(PaymentRejectedException.class, trip::complete);
        assertEquals(TripStatus.IN_PROGRESS, trip.getStatus());
        assertFalse(near.isAvailable());
        assertEquals(new BigDecimal("0.00"), near.getDriver().getEarnings());

        user.setPayment(new Cash());
        trip.complete();
        assertEquals(TripStatus.COMPLETED, trip.getStatus());
    }
}
