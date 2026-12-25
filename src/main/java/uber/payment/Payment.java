package uber.payment;

import java.math.BigDecimal;

/** Forma de pagar un viaje. */
public abstract class Payment {

    /** Cobra el importe o lanza {@link PaymentRejectedException} si no es posible. */
    public final void pay(BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("El importe debe ser mayor que cero");
        }
        charge(amount);
    }

    /** Lo propio de cada método de pago. */
    protected abstract void charge(BigDecimal amount);
}
