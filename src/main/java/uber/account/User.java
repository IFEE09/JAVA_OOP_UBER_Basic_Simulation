package uber.account;

import java.util.Objects;
import uber.payment.Payment;

/** Persona que pide viajes y los paga con su método preferido. */
public class User extends Account {

    private Payment payment;

    public User(String name, String email, Payment payment) {
        super(name, email);
        setPayment(payment);
    }

    public Payment getPayment() {
        return payment;
    }

    public final void setPayment(Payment payment) {
        this.payment = Objects.requireNonNull(payment, "Falta el método de pago");
    }
}
