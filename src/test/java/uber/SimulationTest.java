package uber;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Random;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class SimulationTest {

    private static String run(long seed, int trips) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Clock clock = Clock.fixed(Instant.parse("2026-05-15T12:00:00Z"), ZoneOffset.UTC);
        new Simulation(new Random(seed), clock, new PrintStream(output, true, StandardCharsets.UTF_8)).run(trips);
        return output.toString(StandardCharsets.UTF_8);
    }

    @Test
    void laMismaSemillaDaElMismoResultado() {
        assertEquals(run(7, 20), run(7, 20));
        assertNotEquals(run(7, 20), run(8, 20));
    }

    @Test
    void cadaSolicitudTerminaOSeQuedaSinAuto() {
        MatchResult summary = Pattern.compile("terminados: (\\d+) · Sin auto: (\\d+)")
                .matcher(run(42, 300)).results().findFirst().orElseThrow();
        int completed = Integer.parseInt(summary.group(1));
        int withoutCar = Integer.parseInt(summary.group(2));
        assertEquals(300, completed + withoutCar);
        assertTrue(completed > 0 && withoutCar > 0);
    }
}
