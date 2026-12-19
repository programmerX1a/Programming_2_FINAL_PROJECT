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
        return real.createInvoice(appointment, extras, discountPercent, taxPercent);
    }

    @Override
    public double pay(Invoice invoice, double amount) {
        session.can(Permissions.RECORD_PAYMENTS);
        return real.pay(invoice, amount);
    }
}
