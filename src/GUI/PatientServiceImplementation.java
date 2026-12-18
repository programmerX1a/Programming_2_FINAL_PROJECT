package GUI;

import FileUtil.PatientAdapter;
import FileUtil.PatientWriteAdapter;
import java.util.ArrayList;
import modules.Patient;

public class PatientServiceImplementation implements PatientService {
    private static final String FILE = "patients.txt";
    private final ArrayList<Patient> patients;

    public PatientServiceImplementation() {
        patients = new PatientAdapter().getEntities(FILE);
    }

    @Override
    public void add(Patient p) {
        for (Patient existing : patients)
            if (existing.getID() == p.getID())
                throw new IllegalArgumentException("Duplicate IDs");
        patients.add(p);
        save();
    }

    @Override
    public void update(Patient oldPatient, Patient newPatient) {
        if (oldPatient == null)
            throw new IllegalArgumentException("Select a patient first");
        if (!oldPatient.getStatus())
            throw new IllegalArgumentException("Patient is deactivated and cannot be updated");
        for (Patient existing : patients)
            if (existing != oldPatient && existing.getID() == newPatient.getID())
                throw new IllegalArgumentException("Duplicate IDs");

        patients.set(patients.indexOf(oldPatient), newPatient);
        save();
    }

    @Override
    public void deactivate(Patient p) {
        if (p == null) throw new IllegalArgumentException("Select a patient first");
        p.setActivity(false);
        save();
    }

    @Override
    public ArrayList<Patient> getAll() {
        return patients;
    }

    @Override
    public ArrayList<Patient> search(String name) {
        ArrayList<Patient> results = new ArrayList<>();
        String q = name.trim().toLowerCase();
        for (Patient p : patients)
            if (p.getName().toLowerCase().contains(q))
                results.add(p);
        return results;
    }

    private void save() {
        new PatientWriteAdapter().writeEntities(patients, FILE);
    }
}