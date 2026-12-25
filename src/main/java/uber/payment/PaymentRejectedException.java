package uber.payment;

public class PaymentRejectedException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PaymentRejectedException(String message) {
        super(message);
    }
}
