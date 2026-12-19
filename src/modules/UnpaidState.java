package modules;

public class UnpaidState implements InvoiceState {

    @Override
    public double pay(Invoice invoice, double amount) {
        double taken = invoice.takePayment(amount);          
        invoice.setState(invoice.getBalance() == 0 ? new PaidState() : new PartiallyPaidState());
        return taken;
    }

    @Override
    public InvoiceStatus getStatus() {
        return InvoiceStatus.UNPAID;
    }
}