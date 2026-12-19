package modules;

import exception.InvalidPaymentException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Invoice {
    public record Summary(
            int totalInvoices,
            int unpaidCount,
            int partiallyPaidCount,
            int paidCount,
            BigDecimal totalRevenue,
            BigDecimal totalOutstanding
    ) {}

    private final String invoiceId;
    private final int patientId;
    private final String patientName;
    private final LocalDate issueDate;
    private final List<InvoiceItem> items;
    private final DiscountStrategy discountStrategy;
    private BigDecimal paidAmount;
    private InvoiceState state;

    public Invoice(String invoiceId, int patientId, String patientName,
                   LocalDate issueDate, List<InvoiceItem> items, DiscountStrategy discountStrategy) {
        this(invoiceId, patientId, patientName, issueDate, items, discountStrategy, BigDecimal.ZERO);
    }

    public Invoice(String invoiceId, int patientId, String patientName,
                   LocalDate issueDate, List<InvoiceItem> items,
                   DiscountStrategy discountStrategy, BigDecimal paidAmount) {
        if (invoiceId == null || invoiceId.isBlank()) {
            throw new IllegalArgumentException("Invoice ID cannot be empty.");
        }
        if (patientName == null || patientName.isBlank()) {
            throw new IllegalArgumentException("Patient name cannot be empty.");
        }
        if (issueDate == null) {
            throw new IllegalArgumentException("Issue date cannot be null.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("An invoice must contain at least one item.");
        }
        this.invoiceId = invoiceId.trim();
        this.patientId = patientId;
        this.patientName = patientName.trim().replace(",", " ");
        this.issueDate = issueDate;
        this.items = new ArrayList<>(items);
        this.discountStrategy = (discountStrategy != null)
                ? discountStrategy
                : new DiscountStrategy.NoDiscount();
        this.paidAmount = scale(paidAmount != null ? paidAmount : BigDecimal.ZERO);

        if (this.paidAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Paid amount cannot be negative.");
        }
        if (this.paidAmount.compareTo(getTotalAmount()) > 0) {
            throw new IllegalArgumentException("Paid amount cannot exceed invoice total.");
        }
        updateState();
    }

    private BigDecimal scale(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private void updateState() {
        BigDecimal total = getTotalAmount();
        if (paidAmount.compareTo(BigDecimal.ZERO) == 0 && total.compareTo(BigDecimal.ZERO) > 0) {
            state = InvoiceState.UNPAID;
        } else if (paidAmount.compareTo(total) >= 0) {
            state = InvoiceState.PAID;
        } else {
            state = InvoiceState.PARTIALLY_PAID;
        }
    }

    public void addItem(InvoiceItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Invoice item cannot be null.");
        }
        if (state == InvoiceState.PAID) {
            throw new IllegalStateException("Cannot add items to a fully paid invoice.");
        }
        items.add(item);
        updateState();
    }

    public void removeLastItem() {
        if (items.size() > 1) {
            items.remove(items.size() - 1);
            updateState();
        }
    }

    public void applyPayment(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidPaymentException("Payment amount must be greater than zero.");
        }
        BigDecimal scaled = scale(amount);
        if (state == InvoiceState.PAID) {
            throw new InvalidPaymentException("Invoice " + invoiceId + " is already fully paid.");
        }
        if (scaled.compareTo(getRemainingBalance()) > 0) {
            throw new InvalidPaymentException(
                    "Payment (EGP " + scaled + ") exceeds remaining balance (EGP " + getRemainingBalance() + ").");
        }
        paidAmount = scale(paidAmount.add(scaled));
        updateState();
    }

    public void revertPayment(BigDecimal amount) {
        if (amount == null) {
            return;
        }
        BigDecimal updated = paidAmount.subtract(scale(amount));
        paidAmount = updated.compareTo(BigDecimal.ZERO) < 0 ? scale(BigDecimal.ZERO) : scale(updated);
        updateState();
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public int getPatientId() {
        return patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public List<InvoiceItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public DiscountStrategy getDiscountStrategy() {
        return discountStrategy;
    }

    public BigDecimal getSubtotal() {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (InvoiceItem item : items) {
            subtotal = subtotal.add(item.getLineTotal());
        }
        return scale(subtotal);
    }

    public BigDecimal getDiscountAmount() {
        BigDecimal subtotal = getSubtotal();
        BigDecimal discount = scale(discountStrategy.calculateDiscount(subtotal));
        if (discount.compareTo(BigDecimal.ZERO) < 0) {
            return scale(BigDecimal.ZERO);
        }
        return discount.min(subtotal);
    }

    public BigDecimal getTotalAmount() {
        return scale(getSubtotal().subtract(getDiscountAmount()));
    }

    public BigDecimal getPaidAmount() {
        return paidAmount;
    }

    public BigDecimal getRemainingBalance() {
        BigDecimal remaining = getTotalAmount().subtract(paidAmount);
        return remaining.compareTo(BigDecimal.ZERO) < 0 ? scale(BigDecimal.ZERO) : scale(remaining);
    }

    public InvoiceState getState() {
        return state;
    }
}
