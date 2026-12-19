package GUI;

import FileUtil.InvoiceAdapter;
import FileUtil.InvoiceWriteAdapter;
import FileUtil.MedicineAdapter;
import FileUtil.PrescriptionAdapter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import modules.*;

public class BillingServiceImplementation implements BillingService {
    private static final String INVOICES_FILE = "invoices.txt";
    private static final String MEDICINES_FILE = "medicines.txt";
    private static final String PRESCRIPTIONS_FILE = "prescriptions.txt";

    private final AppointmentService appointments;
    private final ArrayList<Prescription> prescriptions;
    private final ArrayList<Invoice> invoices;

    public BillingServiceImplementation(AppointmentService appointments) {
        this.appointments = appointments;
        ArrayList<Medicine> medicines = new MedicineAdapter().getEntities(MEDICINES_FILE);
        this.prescriptions = new PrescriptionAdapter(appointments.getAll(), medicines).getEntities(PRESCRIPTIONS_FILE);
        this.invoices = new InvoiceAdapter(appointments.getAll()).getEntities(INVOICES_FILE);
    }

    @Override
    public ArrayList<Patient> getPatientsWithCompleted() {
        ArrayList<Patient> result = new ArrayList<>();
        for (Appointment a : appointments.getAll()) {
            if (a.getStatus() != AppointmentStatus.COMPLETED) continue;
            boolean alreadyListed = false;
            for (Patient p : result) {
                if (p.getID() == a.getPatient().getID()) alreadyListed = true;
            }
            if (!alreadyListed) result.add(a.getPatient());
        }
        return result;
    }

    @Override
    public ArrayList<Appointment> getCompletedAppointments(Patient patient) {
        ArrayList<Appointment> result = new ArrayList<>();
        if (patient == null) return result;
        for (Appointment a : appointments.getAll()) {
            if (a.getStatus() == AppointmentStatus.COMPLETED && a.getPatient().getID() == patient.getID())
                result.add(a);
        }
        result.sort(Comparator.comparing(Appointment::getDate).reversed());
        return result;
    }

    @Override
    public boolean hasInvoice(Appointment appointment) {
        if (appointment == null) return false;
        for (Invoice inv : invoices) {
            if (inv.getAppointment().getID() == appointment.getID()) return true;
        }
        return false;
    }

    @Override
    public ArrayList<BillItem> getAutomaticCharges(Appointment appointment) {
        ArrayList<BillItem> charges = new ArrayList<>();
        if (appointment == null) return charges;

        // consultation fee of the appointment's doctor
        charges.add(new ConsultationCharge(appointment.getDoctor()));

        // medicines actually dispensed for this appointment
        for (Prescription p : prescriptions) {
            if (p.getAppointment().getID() != appointment.getID()) continue;
            for (PrescriptionItem item : p.getItems()) {
                if (item.getDispensed() > 0)
                    charges.add(new MedicationCharge(item.getMedicine(), item.getDispensed()));
            }
        }
        return charges;
    }

    @Override
    public Invoice createInvoice(Appointment appointment, List<AdditionalCharge> extras,
                                 double discountPercent, double taxPercent) {
        if (appointment == null)
            throw new IllegalArgumentException("Select a completed appointment");
        if (appointment.getStatus() != AppointmentStatus.COMPLETED)
            throw new IllegalStateException("Only completed appointments can be invoiced");
        if (hasInvoice(appointment))
            throw new IllegalArgumentException("Appointment #" + appointment.getID() + " is already invoiced");

        ArrayList<BillItem> items = getAutomaticCharges(appointment);
        if (extras != null) items.addAll(extras);

        int maxId = 0;
        for (Invoice inv : invoices) maxId = Math.max(maxId, inv.getID());

        // a new invoice starts with nothing paid -> UnpaidState
        Invoice invoice = new Invoice(maxId + 1, appointment, LocalDate.now(), items,
                                      discountPercent, taxPercent, 0);
        invoices.add(invoice);
        new InvoiceWriteAdapter().writeEntities(invoices, INVOICES_FILE);
        return invoice;
    }

    @Override
    public ArrayList<Invoice> getInvoices() {
        return invoices;
    }

    @Override
    public double pay(Invoice invoice, double amount) {
        if (invoice == null)
            throw new IllegalArgumentException("Select an invoice first");
        double taken = invoice.pay(amount);                          // the state decides what happens
        new InvoiceWriteAdapter().writeEntities(invoices, INVOICES_FILE);
        return taken;
    }
}
