package GUI;

import FileUtil.MedicineAdapter;
import FileUtil.PrescriptionAdapter;
import FileUtil.PrescriptionWriteAdapter;
import java.util.ArrayList;
import java.util.List;
import modules.*;

public class ConsultationServiceImplementation implements ConsultationService {
    private static final String MEDICINES_FILE = "medicines.txt";
    private static final String PRESCRIPTIONS_FILE = "prescriptions.txt";

    private final AppointmentService appointments;
    private final ArrayList<Medicine> medicines;
    private final ArrayList<Prescription> prescriptions;

    public ConsultationServiceImplementation(AppointmentService appointments) {
        this.appointments = appointments;
        this.medicines = new MedicineAdapter().getEntities(MEDICINES_FILE);
        this.prescriptions = new PrescriptionAdapter(appointments.getAll(), medicines).getEntities(PRESCRIPTIONS_FILE);
    }

    @Override
    public ArrayList<Patient> getPatientsInProgress() {
        ArrayList<Patient> result = new ArrayList<>();
        for (Appointment a : inProgress())
            if (result.stream().noneMatch(p -> p.getID() == a.getPatient().getID()))
                result.add(a.getPatient());
        return result;
    }

    @Override
    public ArrayList<Doctor> getDoctorsInProgress(Patient patient) {
        ArrayList<Doctor> result = new ArrayList<>();
        for (Appointment a : inProgress())
            if (a.getPatient().getID() == patient.getID()
                    && result.stream().noneMatch(d -> d.getID() == a.getDoctor().getID()))
                result.add(a.getDoctor());
        return result;
    }

    @Override
    public ArrayList<Appointment> getInProgress(Patient patient, Doctor doctor) {
        ArrayList<Appointment> result = new ArrayList<>();
        for (Appointment a : inProgress())
            if (a.getPatient().getID() == patient.getID() && a.getDoctor().getID() == doctor.getID())
                result.add(a);
        return result;
    }

    @Override
    public ArrayList<Medicine> getMedicines() {
        return medicines;
    }

    @Override
    public Prescription complete(Appointment appointment, List<PrescriptionItem> items) {
        if (appointment == null) throw new IllegalArgumentException("Select an in-progress appointment");
        // check BEFORE saving anything, so a failure can't leave a prescription without a completed visit
        if (appointment.getStatus() != AppointmentStatus.IN_PROGRESS)
            throw new IllegalStateException("Only an IN_PROGRESS appointment can be completed");

        Prescription prescription = null;
        if (items != null && !items.isEmpty()) {
            int maxId = 0;
            for (Prescription p : prescriptions) maxId = Math.max(maxId, p.getID());

            prescription = new Prescription(maxId + 1, appointment, PrescriptionStatus.PENDING);
            for (PrescriptionItem item : items) prescription.addItem(item);

            prescriptions.add(prescription);
            new PrescriptionWriteAdapter().writeEntities(prescriptions, PRESCRIPTIONS_FILE);
        }

        appointments.complete(appointment);        // State: IN_PROGRESS → COMPLETED, saved
        return prescription;
    }

    private ArrayList<Appointment> inProgress() {
        ArrayList<Appointment> result = new ArrayList<>();
        for (Appointment a : appointments.getAll())
            if (a.getStatus() == AppointmentStatus.IN_PROGRESS) result.add(a);
        return result;
    }
}