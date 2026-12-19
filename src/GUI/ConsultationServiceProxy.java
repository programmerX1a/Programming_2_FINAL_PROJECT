package GUI;

import exception.UnauthorizedAccessException;
import java.util.ArrayList;
import java.util.List;
import modules.*;

public class ConsultationServiceProxy implements ConsultationService {
    private final ConsultationService real;
    private final Session session;

    public ConsultationServiceProxy(ConsultationService real, Session session) {
        this.real = real;
        this.session = session;
    }

    private void require(Permissions p) {
       session.can(p);
    }

    @Override
    public ArrayList<Patient> getPatientsInProgress() {
        return real.getPatientsInProgress();
    }

    @Override
    public ArrayList<Doctor> getDoctorsInProgress(Patient p) {
        return real.getDoctorsInProgress(p);
    }

    @Override
    public ArrayList<Appointment> getInProgress(Patient p, Doctor d) {
        return real.getInProgress(p, d);
    }

    @Override
    public ArrayList<Medicine> getMedicines() {
        return real.getMedicines();
    }

    @Override
    public Prescription complete(Appointment a, List<PrescriptionItem> items) {
        require(Permissions.COMPLETE_CONSULTATIONS);
        if (items != null && !items.isEmpty()) require(Permissions.PRESCRIBE_MEDICINE);
        Prescription p = real.complete(a, items);
        session.log("completed consultation #" + a.getID() + " for " + a.getPatient().getName()
                + (p == null ? " (no prescription)" : " with prescription #" + p.getID()));
        return p;
    }
}
