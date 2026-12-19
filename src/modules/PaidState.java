package modules;

public class PaidState implements InvoiceState {

    @Override
    public double pay(Invoice invoice, double amount) {
        throw new IllegalStateException("Invoice #" + invoice.getID() + " is already fully paid");
    }

    @Override
    public InvoiceStatus getStatus() {
        return InvoiceStatus.PAID;
    }
}