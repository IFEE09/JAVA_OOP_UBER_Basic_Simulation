package uber;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import uber.payment.Card;
import uber.payment.Cash;
import uber.payment.PaymentRejectedException;
import uber.payment.Paypal;

class PaymentTest {

    private static final Clock MAY_2026 = Clock.fixed(Instant.parse("2026-05-15T12:00:00Z"), ZoneOffset.UTC);

    private static Card card(String number, YearMonth expiration) {
        return new Card(number, expiration, new BigDecimal("100"), MAY_2026);
    }

    @Test
    void laTarjetaDescuentaSuCreditoYSoloMuestraCuatroDigitos() {
        Card card = card("4242 4242 4242 4242", YearMonth.of(2026, 5));
        card.pay(new BigDecimal("99.50"));
        assertEquals(new BigDecimal("0.50"), card.getCredit());
        assertEquals("Tarjeta •••• 4242", card.toString());
        assertThrows(PaymentRejectedException.class, () -> card.pay(BigDecimal.ONE));
    }

    @Test
    void laTarjetaVencidaSeRechaza() {
        Card card = card("4242424242424242", YearMonth.of(2026, 4));
        assertThrows(PaymentRejectedException.class, () -> card.pay(BigDecimal.ONE));
    }

    @ParameterizedTest
    @ValueSource(strings = {"4242424242424241", "1234", "4242-4242-4242-4242", ""})
    void rechazaNumerosDeTarjetaInvalidos(String number) {
        assertThrows(IllegalArgumentException.class, () -> card(number, YearMonth.of(2030, 1)));
    }

    @Test
    void paypalNoGastaMasDeSuSaldo() {
        Paypal paypal = new Paypal("ana@example.com", new BigDecimal("50"));
        assertThrows(PaymentRejectedException.class, () -> paypal.pay(new BigDecimal("50.01")));
        assertEquals(new BigDecimal("50"), paypal.getBalance());
        assertDoesNotThrow(() -> paypal.pay(new BigDecimal("50")));
    }

    @Test
    void ningunMetodoCobraImportesEnCeroONegativos() {
        assertThrows(IllegalArgumentException.class, () -> new Cash().pay(BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> new Cash().pay(new BigDecimal("-1")));
    }
}
