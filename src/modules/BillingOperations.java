package modules;

import java.math.BigDecimal;
import java.util.List;

/**
 * Interface Segregation (ISP): separate contracts so each screen/caller
 * depends only on the billing operations it actually needs.
 */
public interface BillingOperations {

    interface Creator {
        Invoice generateInvoice(Session session, int patientId,
                                List<InvoiceItem> items, DiscountStrategy discountStrategy);

        Invoice addItemToInvoice(Session session, String invoiceId, InvoiceItem item);
    }

    interface Payments {
        Payment recordPayment(Session session, String invoiceId, BigDecimal amount,
                              PaymentMethod method, String rawReference);

        List<Payment> getPaymentHistory(String invoiceId);
    }

    interface Reporter {
        List<Invoice> getAllInvoices();

        List<Invoice> getInvoicesByState(InvoiceState state);

        List<Invoice> searchInvoices(String query);

        Invoice.Summary getSummary(Session session);
    }
}
