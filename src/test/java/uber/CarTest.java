package uber;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import uber.account.Driver;
import uber.car.Car;
import uber.car.SeatMaterial;
import uber.car.UberBlack;
import uber.car.UberPool;
import uber.car.UberSUV;
import uber.car.UberX;
import uber.trip.Location;

class CarTest {

    private final Driver driver = new Driver("Rosa", "rosa@example.com", "LIC-1");
    private final Location place = new Location("Centro", 20.96, -89.62);

    @Test
    void cadaServicioTieneSuCapacidad() {
        assertCapacity(4, new UberX("A", driver, "Nissan", "Versa", place));
        assertCapacity(2, new UberPool("B", driver, "Nissan", "March", place));
        assertCapacity(4, new UberBlack("C", driver, "Audi", "A4", place, SeatMaterial.LEATHER));
        assertCapacity(7, new UberSUV("D", driver, "GMC", "Yukon", place, SeatMaterial.VINYL));
    }

    private static void assertCapacity(int capacity, Car car) {
        assertEquals(capacity, car.getCapacity());
        assertTrue(car.canTake(capacity));
        assertFalse(car.canTake(capacity + 1));
        assertFalse(car.canTake(0));
    }

    @Test
    void elLujoSoloAceptaCiertasMarcas() {
        assertThrows(IllegalArgumentException.class,
                () -> new UberBlack("C", driver, "Nissan", "Versa", place, SeatMaterial.LEATHER));
    }

    @Test
    void unAutoOcupadoNoTomaOtroViaje() {
        Car car = new UberX("A", driver, "Nissan", "Versa", place);
        car.occupy();
        assertFalse(car.canTake(1));
        assertThrows(IllegalStateException.class, car::occupy);
    }

    @Test
    void noSeCreanCuentasConDatosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> new Driver(" ", "rosa@example.com", "LIC-1"));
        assertThrows(IllegalArgumentException.class, () -> new Driver("Rosa", "sin-arroba", "LIC-1"));
        assertThrows(IllegalArgumentException.class, () -> new Driver("Rosa", "rosa@example.com", null));
    }
}
