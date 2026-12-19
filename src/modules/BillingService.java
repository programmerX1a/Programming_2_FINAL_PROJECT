package modules;

import FileUtil.ReaderAdapter;
import FileUtil.WriterAdapter;
import exception.BillingPersistenceException;
import exception.InvalidPaymentException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BillingService implements BillingOperations.Creator,
                                       BillingOperations.Payments,
                                       BillingOperations.Reporter {

    public static final String INVOICES_FILE = "invoices.txt";
    public static final String PAYMENTS_FILE = "payments.txt";
    public static final String PATIENTS_FILE = "patients.txt";

    // Dependency Inversion (DIP): depends on abstractions injected via constructor
    private final ReaderAdapter<Invoice> invoiceReader;
    private final WriterAdapter<Invoice> invoiceWriter;
    private final ReaderAdapter<Payment> paymentReader;
    private final WriterAdapter<Payment> paymentWriter;
    private final ReaderAdapter<Patient> patientReader;

    private final ArrayList<Invoice> invoices = new ArrayList<>();
    private final ArrayList<Payment> payments = new ArrayList<>();

    public BillingService(ReaderAdapter<Invoice> invoiceReader,
                          WriterAdapter<Invoice> invoiceWriter,
                          ReaderAdapter<Payment> paymentReader,
                          WriterAdapter<Payment> paymentWriter,
                          ReaderAdapter<Patient> patientReader) {
        this.invoiceReader = invoiceReader;
        this.invoiceWriter = invoiceWriter;
        this.paymentReader = paymentReader;
        this.paymentWriter = paymentWriter;
        this.patientReader = patientReader;
    }

    public void loadAll() {
        ArrayList<Invoice> loadedInvoices = invoiceReader.getEntities(INVOICES_FILE);
        ArrayList<Payment> loadedPayments = paymentReader.getEntities(PAYMENTS_FILE);
        invoices.clear();
        invoices.addAll(loadedInvoices);
        payments.clear();
        payments.addAll(loadedPayments);
    }

    @Override
    public Invoice generateInvoice(Session session, int patientId,
                                   List<InvoiceItem> items, DiscountStrategy discountStrategy) {
        requirePermission(session, Permissions.GENERATE_INVOICES);

        Patient patient = findPatient(patientId);
        if (patient == null) {
            throw new IllegalArgumentException("Patient with ID " + patientId + " does not exist.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Add at least one billable item before generating an invoice.");
        }

        Invoice invoice = new Invoice(nextInvoiceId(), patient.getID(), patient.getName(),
                LocalDate.now(), items, discountStrategy);
        invoices.add(invoice);
        try {
            invoiceWriter.writeEntities(invoices, INVOICES_FILE);
        } catch (RuntimeException ex) {
            invoices.remove(invoice);
            throw ex;
        }
        return invoice;
    }

    @Override
    public Invoice addItemToInvoice(Session session, String invoiceId, InvoiceItem item) {
        requirePermission(session, Permissions.GENERATE_INVOICES);
        Invoice invoice = requireInvoice(invoiceId);
        invoice.addItem(item);
        try {
            invoiceWriter.writeEntities(invoices, INVOICES_FILE);
        } catch (RuntimeException ex) {
            invoice.removeLastItem();
            throw ex;
        }
        return invoice;
    }

    @Override
    public Payment recordPayment(Session session, String invoiceId, BigDecimal amount,
                                 PaymentMethod method, String rawReference) {
        requirePermission(session, Permissions.RECORD_PAYMENTS);

        Invoice invoice = requireInvoice(invoiceId);
        if (method == null) {
            throw new InvalidPaymentException("Select a valid payment method.");
        }

        String formattedRef = method.validateAndFormatReference(rawReference);
        Payment payment = new Payment(nextPaymentId(), invoice.getInvoiceId(), amount,
                method.getMethodName(), formattedRef, LocalDateTime.now());

        invoice.applyPayment(amount);
        payments.add(payment);

        boolean invoicesSaved = false;
        try {
            invoiceWriter.writeEntities(invoices, INVOICES_FILE);
            invoicesSaved = true;
            paymentWriter.writeEntities(payments, PAYMENTS_FILE);
            return payment;
        } catch (RuntimeException ex) {
            payments.remove(payment);
            invoice.revertPayment(amount);
            if (invoicesSaved) {
                try {
                    invoiceWriter.writeEntities(invoices, INVOICES_FILE);
                } catch (RuntimeException ignored) {
                }
            }
            throw ex;
        }
    }

    @Override
    public List<Payment> getPaymentHistory(String invoiceId) {
        List<Payment> history = new ArrayList<>();
        for (Payment p : payments) {
            if (p.getInvoiceId().equals(invoiceId)) {
                history.add(p);
            }
        }
        return Collections.unmodifiableList(history);
    }

    @Override
    public List<Invoice> getAllInvoices() {
        return Collections.unmodifiableList(invoices);
    }

    @Override
    public List<Invoice> getInvoicesByState(InvoiceState state) {
        if (state == null) {
            return getAllInvoices();
        }
        List<Invoice> result = new ArrayList<>();
        for (Invoice inv : invoices) {
            if (inv.getState() == state) {
                result.add(inv);
            }
        }
        return result;
    }

    @Override
    public List<Invoice> searchInvoices(String query) {
        if (query == null || query.isBlank()) {
            return getAllInvoices();
        }
        String needle = query.trim().toLowerCase();
        List<Invoice> result = new ArrayList<>();
        for (Invoice inv : invoices) {
            if (inv.getInvoiceId().toLowerCase().contains(needle)
                    || inv.getPatientName().toLowerCase().contains(needle)
                    || Integer.toString(inv.getPatientId()).contains(needle)) {
                result.add(inv);
            }
        }
        return result;
    }

    @Override
    public Invoice.Summary getSummary(Session session) {
        requirePermission(session, Permissions.VIEW_BILLING_REPORTS);
        int unpaid = 0;
        int partial = 0;
        int paid = 0;
        BigDecimal revenue = BigDecimal.ZERO;
        BigDecimal outstanding = BigDecimal.ZERO;

        for (Invoice inv : invoices) {
            switch (inv.getState()) {
                case UNPAID -> unpaid++;
                case PARTIALLY_PAID -> partial++;
                case PAID -> paid++;
            }
            revenue = revenue.add(inv.getPaidAmount());
            outstanding = outstanding.add(inv.getRemainingBalance());
        }
        return new Invoice.Summary(
                invoices.size(),
                unpaid,
                partial,
                paid,
                revenue.setScale(2, RoundingMode.HALF_UP),
                outstanding.setScale(2, RoundingMode.HALF_UP)
        );
    }

    private void requirePermission(Session session, Permissions permission) {
        if (session == null || session.getUser() == null) {
            throw new IllegalStateException("No active user session.");
        }
        session.can(permission);
    }

    private Invoice requireInvoice(String invoiceId) {
        for (Invoice inv : invoices) {
            if (inv.getInvoiceId().equals(invoiceId)) {
                return inv;
            }
        }
        throw new IllegalArgumentException("Invoice not found: " + invoiceId);
    }

    private Patient findPatient(int patientId) {
        ArrayList<Patient> loaded = patientReader.getEntities(PATIENTS_FILE);
        if (loaded == null) {
            throw new BillingPersistenceException("Unable to load patients from " + PATIENTS_FILE);
        }
        for (Patient p : loaded) {
            if (p.getID() == patientId) {
                return p;
            }
        }
        return null;
    }

    private String nextInvoiceId() {
        int year = LocalDate.now().getYear();
        int max = 0;
        String prefix = "INV-" + year + "-";
        for (Invoice inv : invoices) {
            if (inv.getInvoiceId().startsWith(prefix)) {
                try {
                    int seq = Integer.parseInt(inv.getInvoiceId().substring(prefix.length()));
                    if (seq > max) {
                        max = seq;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return String.format("%s%04d", prefix, max + 1);
    }

    private String nextPaymentId() {
        int max = 0;
        for (Payment p : payments) {
            if (p.getPaymentId().startsWith("PAY-")) {
                try {
                    int seq = Integer.parseInt(p.getPaymentId().substring(4));
                    if (seq > max) {
                        max = seq;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return String.format("PAY-%04d", max + 1);
    }
}
