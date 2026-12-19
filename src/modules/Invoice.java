package modules;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Invoice implements BillItem {
    private final int ID;
    private final Appointment appointment;
    private final LocalDate date;
    private final ArrayList<BillItem> items = new ArrayList<>();
    private final double discountPercent;
    private final double taxPercent;
    private double paidAmount;
    private InvoiceState state;                              // State pattern

    public Invoice(int ID, Appointment appointment, LocalDate date, List<? extends BillItem> items,
                   double discountPercent, double taxPercent, double paidAmount) {
        if (appointment == null)
            throw new IllegalArgumentException("Invoice needs an appointment");
        if (date == null)
            throw new IllegalArgumentException("Invoice needs a date");
        if (discountPercent < 0 || discountPercent > 100)
            throw new IllegalArgumentException("Discount must be between 0 and 100");
        if (taxPercent < 0 || taxPercent > 100)
            throw new IllegalArgumentException("Tax must be between 0 and 100");
        if (paidAmount < 0)
            throw new IllegalArgumentException("Paid amount cannot be negative");

        this.ID = ID;
        this.appointment = appointment;
        this.date = date;
        this.items.addAll(items);
        this.discountPercent = discountPercent;
        this.taxPercent = taxPercent;
        this.paidAmount = Math.min(round2(paidAmount), round2(getFinalTotal()));
        this.state = initialState();                         // e.g. when loading from the file
    }

    // ── Composite: the invoice's total is the sum of its items ──
    @Override
    public double getTotal() {
        double sum = 0;
        for (BillItem item : items) {
            sum += item.getTotal();
        }
        return sum;
    }

    @Override
    public String describe() {
        StringBuilder sb = new StringBuilder();
        sb.append("Invoice #").append(ID)
          .append(" - ").append(appointment.getPatient().getName())
          .append(" (").append(date).append(")\n");
        for (BillItem item : items) {
            sb.append(item.describe()).append("\n");
        }
        sb.append(String.format("Subtotal: %.2f", getTotal()));
        return sb.toString();
    }

    // ── Decorators: wrap the invoice with the adjustments that apply (tax last) ──
    public BillItem finalBill() {
        BillItem bill = this;
        if (discountPercent > 0) bill = new DiscountDecorator(bill, discountPercent);
        if (taxPercent > 0)      bill = new TaxDecorator(bill, taxPercent);
        return bill;
    }

    public double getFinalTotal() {
        return finalBill().getTotal();
    }

    // ── Payment: the current state decides what happens ──
    public double pay(double amount) {
        return state.pay(this, amount);
    }

    public InvoiceStatus getStatus() {
        return state.getStatus();
    }

    public double getBalance() {
        return Math.max(0, round2(round2(getFinalTotal()) - paidAmount));
    }

    // used only by the state classes (same package)
    double takePayment(double amount) {
        if (amount <= 0)
            throw new IllegalArgumentException("Payment must be a positive amount");
        double taken = Math.min(round2(amount), getBalance());   // never more than what is owed
        paidAmount = round2(paidAmount + taken);
        return taken;
    }

    void setState(InvoiceState state) {
        this.state = state;
    }

    private InvoiceState initialState() {
        if (getBalance() == 0) return new PaidState();          // fully paid (or nothing to pay)
        if (paidAmount <= 0)   return new UnpaidState();
        return new PartiallyPaidState();
    }

    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    // ── getters ──

    public int getID() {
        return ID;
    }

    public Appointment getAppointment() {
        return appointment;
    }

    public LocalDate getDate() {
        return date;
    }

    public ArrayList<BillItem> getItems() {
        return items;
    }

    public double getDiscountPercent() {
        return discountPercent;
    }

    public double getTaxPercent() {
        return taxPercent;
    }

    public double getPaidAmount() {
        return paidAmount;
    }
}
