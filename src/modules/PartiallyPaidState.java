package modules;

public class PartiallyPaidState implements InvoiceState {

    @Override
    public double pay(Invoice invoice, double amount) {
        double taken = invoice.takePayment(amount);
        if (invoice.getBalance() == 0) {
            invoice.setState(new PaidState());               // settled
        }                                                    // otherwise stays PARTIALLY_PAID
        return taken;
    }

    @Override
    public InvoiceStatus getStatus() {
        return InvoiceStatus.PARTIALLY_PAID;
    }
}
