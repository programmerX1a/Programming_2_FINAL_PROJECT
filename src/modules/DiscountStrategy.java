package modules;

import java.math.BigDecimal;
import java.math.RoundingMode;

public interface DiscountStrategy {
    /**
     * LSP contract: always returns a value in [0, subtotal].
     */
    BigDecimal calculateDiscount(BigDecimal subtotal);

    String getLabel();

    String serialize();

    static DiscountStrategy create(String type, BigDecimal value) {
        if (type == null || type.isBlank() || type.equalsIgnoreCase("None")) {
            return new NoDiscount();
        }
        if (value == null) {
            throw new IllegalArgumentException("Enter a discount value.");
        }
        return switch (type.toUpperCase()) {
            case "PERCENT", "PERCENTAGE" -> new Percentage(value);
            case "FIXED", "FIXED AMOUNT" -> new FixedAmount(value);
            default -> throw new IllegalArgumentException("Unknown discount type: " + type);
        };
    }

    static DiscountStrategy deserialize(String raw) {
        if (raw == null || raw.isBlank() || raw.equals("NONE")) {
            return new NoDiscount();
        }
        String[] parts = raw.split(":");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Malformed discount value: " + raw);
        }
        return create(parts[0], new BigDecimal(parts[1]));
    }

    class NoDiscount implements DiscountStrategy {
        @Override
        public BigDecimal calculateDiscount(BigDecimal subtotal) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        @Override
        public String getLabel() {
            return "No Discount";
        }

        @Override
        public String serialize() {
            return "NONE";
        }
    }

    class Percentage implements DiscountStrategy {
        private final BigDecimal percent;

        public Percentage(BigDecimal percent) {
            if (percent == null || percent.compareTo(BigDecimal.ZERO) < 0
                    || percent.compareTo(BigDecimal.valueOf(100)) > 0) {
                throw new IllegalArgumentException("Discount percentage must be between 0 and 100.");
            }
            this.percent = percent.setScale(2, RoundingMode.HALF_UP);
        }

        @Override
        public BigDecimal calculateDiscount(BigDecimal subtotal) {
            if (subtotal == null || subtotal.compareTo(BigDecimal.ZERO) <= 0) {
                return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            }
            return subtotal.multiply(percent)
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }

        @Override
        public String getLabel() {
            return percent.stripTrailingZeros().toPlainString() + "% Off";
        }

        @Override
        public String serialize() {
            return "PERCENT:" + percent.toPlainString();
        }
    }

    class FixedAmount implements DiscountStrategy {
        private final BigDecimal amount;

        public FixedAmount(BigDecimal amount) {
            if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Discount amount cannot be negative.");
            }
            this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        }

        @Override
        public BigDecimal calculateDiscount(BigDecimal subtotal) {
            if (subtotal == null || subtotal.compareTo(BigDecimal.ZERO) <= 0) {
                return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            }
            return amount.min(subtotal).setScale(2, RoundingMode.HALF_UP);
        }

        @Override
        public String getLabel() {
            return "EGP " + amount.toPlainString() + " Off";
        }

        @Override
        public String serialize() {
            return "FIXED:" + amount.toPlainString();
        }
    }
}
