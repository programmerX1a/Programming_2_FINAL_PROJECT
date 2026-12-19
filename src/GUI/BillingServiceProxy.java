package GUI;

import exception.UnauthorizedAccessException;
import java.util.ArrayList;
import java.util.List;
import modules.*;

public class BillingServiceProxy implements BillingService {
    private final BillingService real;
    private final Session session;

    public BillingServiceProxy(BillingService real, Session session) {
        this.real = real;
        this.session = session;
    }

    @Override
    public ArrayList<Patient> getPatientsWithCompleted() {
        return real.getPatientsWithCompleted();
    }

    @Override
    public ArrayList<Appointment> getCompletedAppointments(Patient patient) {
        return real.getCompletedAppointments(patient);
    }

    @Override
    public boolean hasInvoice(Appointment appointment) {
        return real.hasInvoice(appointment);
    }

    @Override
    public ArrayList<BillItem> getAutomaticCharges(Appointment appointment) {
        return real.getAutomaticCharges(appointment);
    }

    @Override
    public ArrayList<Invoice> getInvoices() {
        return real.getInvoices();
    }

    @Override
    public Invoice createInvoice(Appointment appointment, List<AdditionalCharge> extras,
                                 double discountPercent, double taxPercent) {
        session.can(Permissions.GENERATE_INVOICES);
        Invoice invoice = real.createInvoice(appointment, extras, discountPercent, taxPercent);
        session.log(String.format("generated invoice #%d (%.2f) for %s",
                invoice.getID(), invoice.getFinalTotal(), appointment.getPatient().getName()));
        return invoice;
    }

    @Override
    public double pay(Invoice invoice, double amount) {
        session.can(Permissions.RECORD_PAYMENTS);
        double taken = real.pay(invoice, amount);
        session.log(String.format("recorded payment of %.2f on invoice #%d (%s)",
                taken, invoice.getID(), invoice.getStatus()));
        return taken;
    }
}
