package GUI;

import exception.*;
import java.util.ArrayList;
import modules.Patient;
import modules.Permissions;
import modules.Session;

public class PatientServiceProxy implements PatientService {
    private final PatientService real;          // the real service it guards
    private final Session session;

    public PatientServiceProxy(PatientService real, Session session) {
        this.real = real;
        this.session = session;
    }

    private void require(Permissions p) {
            session.can(p);        
    }

    @Override
    public void add(Patient p) {
        require(Permissions.REGISTER_PATIENTS);
        real.add(p);
        session.log("registered patient " + p.getName());
    }

    @Override
    public void update(Patient oldPatient, Patient newPatient) {
        require(Permissions.UPDATE_PATIENTS);
        real.update(oldPatient, newPatient);
        session.log("updated patient " + oldPatient.getName());
    }

    @Override
    public void deactivate(Patient p) {
        require(Permissions.UPDATE_PATIENTS);
        real.deactivate(p);
        session.log("deactivated patient " + p.getName());
    }

    @Override
    public ArrayList<Patient> getAll() {
        return real.getAll();                   
    }

    @Override
    public ArrayList<Patient> search(String name) {
        return real.search(name);
    }
}