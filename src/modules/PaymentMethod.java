package modules;

import exception.InvalidPaymentException;

public interface PaymentMethod {
    String getMethodName();

    String validateAndFormatReference(String rawReference);

    static PaymentMethod create(String methodName) {
        if (methodName == null || methodName.isBlank()) {
            throw new IllegalArgumentException("Select a payment method.");
        }
        return switch (methodName.trim().toLowerCase()) {
            case "cash" -> new Cash();
            case "card" -> new Card();
            case "bank transfer" -> new BankTransfer();
            default -> throw new IllegalArgumentException("Unsupported payment method: " + methodName);
        };
    }

    class Cash implements PaymentMethod {
        @Override
        public String getMethodName() {
            return "Cash";
        }

        @Override
        public String validateAndFormatReference(String rawReference) {
            return (rawReference == null || rawReference.isBlank())
                    ? "CASH-COUNTER"
                    : rawReference.trim().replace(",", " ");
        }
    }

    class Card implements PaymentMethod {
        @Override
        public String getMethodName() {
            return "Card";
        }

        @Override
        public String validateAndFormatReference(String rawReference) {
            if (rawReference == null || !rawReference.trim().matches("\\d{4}")) {
                throw new InvalidPaymentException("Card payment requires the last 4 digits as reference.");
            }
            return "****-" + rawReference.trim();
        }
    }

    class BankTransfer implements PaymentMethod {
        @Override
        public String getMethodName() {
            return "Bank Transfer";
        }

        @Override
        public String validateAndFormatReference(String rawReference) {
            if (rawReference == null || rawReference.trim().length() < 4) {
                throw new InvalidPaymentException("Bank transfer requires a reference (at least 4 characters).");
            }
            return rawReference.trim().replace(",", " ");
        }
    }
}
