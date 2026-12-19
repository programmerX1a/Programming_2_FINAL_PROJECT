package modules;

public class DiscountDecorator extends BillDecorator {
    private final double percent;

    public DiscountDecorator(BillItem bill, double percent) {
        super(bill);
        if (percent < 0 || percent > 100)
            throw new IllegalArgumentException("Discount must be between 0 and 100");
        this.percent = percent;
    }

    @Override
    public double getTotal() {
        return super.getTotal() * (1 - percent / 100);
    }

    @Override
    public String describe() {
        return super.describe()
                + String.format("%nDiscount %.1f%%: -%.2f", percent, super.getTotal() - getTotal());
    }
}
