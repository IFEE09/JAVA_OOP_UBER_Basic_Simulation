package uber.account;

import java.math.BigDecimal;
import uber.Validate;

/** Persona que conduce. Acumula lo que gana en cada viaje terminado. */
public class Driver extends Account {

    private final String license;
    private BigDecimal earnings = new BigDecimal("0.00");

    public Driver(String name, String email, String license) {
        super(name, email);
        this.license = Validate.text(license, "la licencia");
    }

    public String getLicense() {
        return license;
    }

    public BigDecimal getEarnings() {
        return earnings;
    }

    public void earn(BigDecimal amount) {
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("La ganancia no puede ser negativa");
        }
        earnings = earnings.add(amount);
    }
}
