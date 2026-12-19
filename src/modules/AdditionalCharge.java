package modules;

public class AdditionalCharge implements BillItem {
    private final String description;
    private final int quantity;
    private final double unitPrice;

    public AdditionalCharge(String description, int quantity, double unitPrice) {
        if (description == null || description.isBlank())
            throw new IllegalArgumentException("Description is required");
        if (description.contains(","))
            throw new IllegalArgumentException("Description cannot contain commas");
        if (quantity <= 0)
            throw new IllegalArgumentException("Quantity must be positive");
        if (unitPrice < 0)
            throw new IllegalArgumentException("Price cannot be negative");
        this.description = description.trim();
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getDescription() {
        return description;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    @Override
    public double getTotal() {
        return quantity * unitPrice;
    }

    @Override
    public String describe() {
        return String.format("%-30s x%-3d @ %8.2f = %9.2f", description, quantity, unitPrice, getTotal());
    }
}
