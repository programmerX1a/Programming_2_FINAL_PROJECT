package modules;

public interface InvoiceState {
    /**
     * Handles a payment in this state.
     * @return the amount actually taken (at most the remaining balance)
     */
    double pay(Invoice invoice, double amount);

    InvoiceStatus getStatus();
}