package modules;

public class Medicine {
    private  int ID;
    private String name;
    private double unitPrice;
    private int quantity;

    public Medicine(int ID, String name, double unitPrice, int quantity) {
        this.ID = ID;
        update(ID,name, unitPrice, quantity);
    }
  


    public void update(int ID, String name, double unitPrice, int quantity) {
        if (ID <= 0) throw new IllegalArgumentException("ID must be a positive number");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Medicine name cannot be empty");
        if (unitPrice < 0) throw new IllegalArgumentException("Price cannot be negative");
        if (quantity < 0)  throw new IllegalArgumentException("Quantity cannot be negative");
        this.ID = ID;
        this.name = name.trim();
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public void removeStock(int amount) {
        if (amount < 0 || amount > quantity)
            throw new IllegalArgumentException("Not enough " + name + " in stock (have " + quantity + ")");
        quantity -= amount;
    }

    public int getID()           { return ID; }
    public String getName()      { return name; }
    public double getUnitPrice() { return unitPrice; }
    public int getQuantity()     { return quantity; }

    @Override
    public String toString() { return name; }
}