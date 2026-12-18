package GUI;

import java.util.ArrayList;
import modules.Patient;

public interface PatientService {
    void add(Patient p);
    void update(Patient oldPatient, Patient newPatient);
    void deactivate(Patient p);
    ArrayList<Patient> getAll();
    ArrayList<Patient> search(String name);
}