package uber.payment;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.YearMonth;
import java.util.Objects;

/** Tarjeta con límite de crédito. Solo conserva los últimos cuatro dígitos; el CVV ni siquiera se pide. */
public class Card extends Payment {

    private final String lastDigits;
    private final YearMonth expiration;
    private final Clock clock;
    private BigDecimal credit;

    public Card(String number, YearMonth expiration, BigDecimal credit, Clock clock) {
        String digits = Objects.requireNonNull(number, "Falta el número").replace(" ", "");
        if (!digits.matches("\\d{13,19}") || !passesLuhn(digits)) {
            throw new IllegalArgumentException("Número de tarjeta inválido");
        }
        this.lastDigits = digits.substring(digits.length() - 4);
        this.expiration = Objects.requireNonNull(expiration, "Falta el vencimiento");
        this.credit = Objects.requireNonNull(credit, "Falta el límite de crédito");
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    protected void charge(BigDecimal amount) {
        if (expiration.isBefore(YearMonth.now(clock))) {
            throw new PaymentRejectedException("Tarjeta vencida");
        }
        if (credit.compareTo(amount) < 0) {
            throw new PaymentRejectedException("Crédito insuficiente");
        }
        credit = credit.subtract(amount);
    }

    public BigDecimal getCredit() {
        return credit;
    }

    /** Algoritmo de Luhn: detecta números mal escritos. */
    private static boolean passesLuhn(String digits) {
        int sum = 0;
        for (int i = 0; i < digits.length(); i++) {
            int digit = digits.charAt(digits.length() - 1 - i) - '0';
            if (i % 2 == 1) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }
            sum += digit;
        }
        return sum % 10 == 0;
    }

    @Override
    public String toString() {
        return "Tarjeta •••• " + lastDigits;
    }
}
