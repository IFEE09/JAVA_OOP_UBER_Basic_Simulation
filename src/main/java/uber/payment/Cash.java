package uber.payment;

import java.math.BigDecimal;

/** Efectivo: se entrega al terminar el viaje, así que nunca se rechaza. */
public class Cash extends Payment {

    @Override
    protected void charge(BigDecimal amount) {
        // Se paga en mano: no hay nada que autorizar.
    }

    @Override
    public String toString() {
        return "Efectivo";
    }
}
