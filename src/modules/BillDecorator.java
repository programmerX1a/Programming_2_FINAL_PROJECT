package modules;

public abstract class BillDecorator implements BillItem {
    private final BillItem bill;

    protected BillDecorator(BillItem bill) {
        if (bill == null)
            throw new IllegalArgumentException("Nothing to decorate");
        this.bill = bill;
    }

    @Override
    public double getTotal() {
        return bill.getTotal();
    }

    @Override
    public String describe() {
        return bill.describe();
    }
}
