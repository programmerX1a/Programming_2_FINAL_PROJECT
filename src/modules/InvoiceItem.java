package modules;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class InvoiceItem {
    public enum Type {
        CONSULTATION,
        SERVICE,
        MEDICATION
    }

    private final Type type;
    private final String description;
    private final int quantity;
    private final BigDecimal unitPrice;

    public InvoiceItem(Type type, String description, int quantity, BigDecimal unitPrice) {
        if (type == null) {
            throw new IllegalArgumentException("Item type is required.");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Item description cannot be empty.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Unit price cannot be negative.");
        }
        this.type = type;
        this.description = sanitize(description.trim());
        this.quantity = quantity;
        this.unitPrice = unitPrice.setScale(2, RoundingMode.HALF_UP);
    }

    private String sanitize(String value) {
        return value.replace(",", " ").replace("|", "/").replace(":", "-");
    }

    public Type getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getLineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }
}
