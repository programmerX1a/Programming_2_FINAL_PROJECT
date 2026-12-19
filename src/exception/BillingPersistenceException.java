package exception;

public class BillingPersistenceException extends RuntimeException {
    public BillingPersistenceException(String message) {
        super(message);
    }

    public BillingPersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
