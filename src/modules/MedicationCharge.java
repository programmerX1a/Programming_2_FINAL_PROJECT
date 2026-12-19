package modules;

public class MedicationCharge implements BillItem {
    private final String medicineName;
    private final int quantity;
    private final double unitPrice;

    public MedicationCharge(Medicine medicine, int quantity) {
        this(medicine.getName(), quantity, medicine.getUnitPrice());
    }

    public MedicationCharge(String medicineName, int quantity, double unitPrice) {
        if (medicineName == null || medicineName.isBlank())
            throw new IllegalArgumentException("Medicine is required");
        if (quantity <= 0)
            throw new IllegalArgumentException("Quantity must be positive");
        if (unitPrice < 0)
            throw new IllegalArgumentException("Price cannot be negative");
        this.medicineName = medicineName.trim();
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getMedicineName() {
        return medicineName;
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
        return String.format("%-30s x%-3d @ %8.2f = %9.2f", medicineName, quantity, unitPrice, getTotal());
    }
}
