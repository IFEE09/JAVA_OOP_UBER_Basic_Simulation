package uber;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.Random;

public final class Main {

    private static final int DEFAULT_TRIPS = 8;

    private Main() {
    }

    /** Uso: {@code uber-simulation [viajes] [semilla]}. */
    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        try {
            int trips = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_TRIPS;
            long seed = args.length > 1 ? Long.parseLong(args[1]) : System.nanoTime();
            if (trips < 1 || trips > 1000) {
                throw new NumberFormatException();
            }
            new Simulation(new Random(seed), Clock.systemDefaultZone(), out).run(trips);
        } catch (NumberFormatException invalid) {
            out.println("Uso: java -jar uber-simulation.jar [viajes de 1 a 1000] [semilla]");
            System.exit(1);
        }
    }
}
