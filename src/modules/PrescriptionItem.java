package modules;

public class PrescriptionItem {
    private final Medicine medicine;
    private final int quantity;          // prescribed
    private int dispensed;               // given so far
    private final String instructions;   // e.g. "1 tablet twice a day for 5 days"

    public PrescriptionItem(Medicine medicine, int quantity, int dispensed, String instructions) {
        if (medicine == null) throw new IllegalArgumentException("Medicine is required");
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
        if (dispensed < 0 || dispensed > quantity) throw new IllegalArgumentException("Invalid dispensed amount");
        this.medicine = medicine;
        this.quantity = quantity;
        this.dispensed = dispensed;
        this.instructions = instructions == null ? "" : instructions;
    }

    public int remaining()            { return quantity - dispensed; }
    public void addDispensed(int n)   { dispensed += n; }

    public Medicine getMedicine()     { return medicine; }
    public int getQuantity()          { return quantity; }
    public int getDispensed()         { return dispensed; }
    public String getInstructions()   { return instructions; }
}