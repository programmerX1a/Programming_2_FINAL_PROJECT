package GUI;

import exception.UnauthorizedAccessException;
import java.util.ArrayList;
import modules.Department;
import modules.Doctor;
import modules.Permissions;
import modules.Schedule;
import modules.Session;

public class DoctorProxyService implements DoctorService {
    private final DoctorService real;
    private final Session session;

    public DoctorProxyService(DoctorService real, Session session) {
        this.real = real;
        this.session = session;
    }

    private void require(Permissions p) {
        session.can(p);       
    }

    // viewing: open to anyone who can see the page
    @Override public ArrayList<Doctor> getAllDoctors()              { return real.getAllDoctors(); }
    @Override public ArrayList<Doctor> searchDoctors(String text)   { return real.searchDoctors(text); }
    @Override public ArrayList<Department> getAllDepartments()      { return real.getAllDepartments(); }

    // doctors + schedules: MANAGE_DOCTORS
    @Override public void addDoctor(Doctor d)                       { require(Permissions.MANAGE_DOCTORS); real.addDoctor(d); }
    @Override public void updateDoctor(Doctor oldD, Doctor newD)    { require(Permissions.MANAGE_DOCTORS); real.updateDoctor(oldD, newD); }
    @Override public void removeDoctor(Doctor d)                    { require(Permissions.MANAGE_DOCTORS); real.removeDoctor(d); }
    @Override public void addSchedule(Doctor d, Schedule s)         { require(Permissions.MANAGE_DOCTORS); real.addSchedule(d, s); }
    @Override public void removeSchedule(Doctor d, Schedule s)      { require(Permissions.MANAGE_DOCTORS); real.removeSchedule(d, s); }

    // departments: MANAGE_DEPARTMENTS
    @Override public Department addDepartment(String name)          { require(Permissions.MANAGE_DEPARTMENTS); return real.addDepartment(name); }
    @Override public void removeDepartment(Department dep)          { require(Permissions.MANAGE_DEPARTMENTS); real.removeDepartment(dep); }
}