package modules;

public class TaxDecorator extends BillDecorator {
    private final double percent;

    public TaxDecorator(BillItem bill, double percent) {
        super(bill);
        if (percent < 0 || percent > 100)
            throw new IllegalArgumentException("Tax must be between 0 and 100");
        this.percent = percent;
    }

    @Override
    public double getTotal() {
        return super.getTotal() * (1 + percent / 100);
    }

    @Override
    public String describe() {
        return super.describe()
                + String.format("%nTax %.1f%%: +%.2f", percent, getTotal() - super.getTotal());
    }
}
