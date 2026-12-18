package GUI;

import java.util.ArrayList;
import java.util.List;
import modules.*;

public interface ConsultationService {
    ArrayList<Patient> getPatientsInProgress();
    ArrayList<Doctor> getDoctorsInProgress(Patient patient);
    ArrayList<Appointment> getInProgress(Patient patient, Doctor doctor);
    ArrayList<Medicine> getMedicines();

    // saves the prescription (if any items) as PENDING, then completes the appointment
    Prescription complete(Appointment appointment, List<PrescriptionItem> items);
}