package GUI;

import java.util.ArrayList;
import java.util.List;
import modules.*;

public interface BillingService {
    ArrayList<Patient> getPatientsWithCompleted();
    ArrayList<Appointment> getCompletedAppointments(Patient patient);
    boolean hasInvoice(Appointment appointment);
    ArrayList<BillItem> getAutomaticCharges(Appointment appointment);
    Invoice createInvoice(Appointment appointment, List<AdditionalCharge> extras,
                          double discountPercent, double taxPercent);
    ArrayList<Invoice> getInvoices();
    double pay(Invoice invoice, double amount);      // returns the amount actually taken
}
