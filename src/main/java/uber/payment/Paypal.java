package uber.payment;

import java.math.BigDecimal;
import java.util.Objects;
import uber.Validate;

/** Cuenta de PayPal con saldo. */
public class Paypal extends Payment {

    private final String email;
    private BigDecimal balance;

    public Paypal(String email, BigDecimal balance) {
        this.email = Validate.email(email);
        this.balance = Objects.requireNonNull(balance, "Falta el saldo");
    }

    @Override
    protected void charge(BigDecimal amount) {
        if (balance.compareTo(amount) < 0) {
            throw new PaymentRejectedException("Saldo insuficiente en PayPal");
        }
        balance = balance.subtract(amount);
    }

    public BigDecimal getBalance() {
        return balance;
    }

    @Override
    public String toString() {
        return "PayPal (" + email + ")";
    }
}
