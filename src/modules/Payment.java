package modules;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

public class Payment {
    private final String paymentId;
    private final String invoiceId;
    private final BigDecimal amount;
    private final String methodName;
    private final String reference;
    private final LocalDateTime paidAt;

    public Payment(String paymentId, String invoiceId, BigDecimal amount,
                   String methodName, String reference, LocalDateTime paidAt) {
        if (paymentId == null || paymentId.isBlank()) {
            throw new IllegalArgumentException("Payment ID cannot be empty.");
        }
        if (invoiceId == null || invoiceId.isBlank()) {
            throw new IllegalArgumentException("Invoice ID cannot be empty.");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero.");
        }
        if (methodName == null || methodName.isBlank()) {
            throw new IllegalArgumentException("Payment method cannot be empty.");
        }
        if (paidAt == null) {
            throw new IllegalArgumentException("Payment timestamp cannot be null.");
        }
        this.paymentId = paymentId.trim();
        this.invoiceId = invoiceId.trim();
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        this.methodName = methodName.trim();
        this.reference = (reference == null || reference.isBlank())
                ? "NONE"
                : reference.trim().replace(",", " ");
        this.paidAt = paidAt;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getMethodName() {
        return methodName;
    }

    public String getReference() {
        return reference;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }
}
