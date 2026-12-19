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
    @Override public void addDoctor(Doctor d)                       { require(Permissions.MANAGE_DOCTORS); real.addDoctor(d);  session.log("added doctor " + d.getName());}
    @Override public void updateDoctor(Doctor oldD, Doctor newD)    { require(Permissions.MANAGE_DOCTORS); real.updateDoctor(oldD, newD); session.log("updated doctor " + oldD.getName());}
    @Override public void removeDoctor(Doctor d)                    { require(Permissions.MANAGE_DOCTORS); real.removeDoctor(d); session.log("removed doctor " + d.getName()); }
    @Override public void addSchedule(Doctor d, Schedule s)         { require(Permissions.MANAGE_DOCTORS); real.addSchedule(d, s);  session.log("added schedule for doctor"+d.getName() );}
    @Override public void removeSchedule(Doctor d, Schedule s)      { require(Permissions.MANAGE_DOCTORS); real.removeSchedule(d, s); session.log("removed schedule for doctor"+d.getName() );}

    // departments: MANAGE_DEPARTMENTS
    @Override public Department addDepartment(String name)          { require(Permissions.MANAGE_DEPARTMENTS); session.log("added department " + name); return real.addDepartment(name); }
    @Override public void removeDepartment(Department dep)          { require(Permissions.MANAGE_DEPARTMENTS); session.log("removed department " + dep.getName());real.removeDepartment(dep); }
}