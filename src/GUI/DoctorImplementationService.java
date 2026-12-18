package GUI;

import FileUtil.DepartmentAdapter;
import FileUtil.DepartmentWriteAdapter;
import FileUtil.DoctorAdapter;
import FileUtil.DoctorWriteAdapter;
import FileUtil.ScheduleWriteAdapter;
import java.util.ArrayList;
import modules.Department;
import modules.Doctor;
import modules.Schedule;

public class DoctorImplementationService implements DoctorService {
    private static final String DOCTORS_FILE = "doctors.txt";
    private static final String DEPARTMENTS_FILE = "departments.txt";
    private static final String SCHEDULES_FILE = "schedules.txt";

    private final ArrayList<Doctor> doctors;
    private final ArrayList<Department> departments;

    public DoctorImplementationService() {
        departments = new DepartmentAdapter().getEntities(DEPARTMENTS_FILE);
        doctors = new DoctorAdapter(DEPARTMENTS_FILE, SCHEDULES_FILE).getEntities(DOCTORS_FILE);
    }

    // ───── doctors ─────

    @Override
    public ArrayList<Doctor> getAllDoctors() {
        return doctors;
    }

    @Override
    public void addDoctor(Doctor d) {
        for (Doctor existing : doctors)
            if (existing.getID() == d.getID())
                throw new IllegalArgumentException("Duplicate doctor ID " + d.getID());
        doctors.add(d);
        saveDoctors();
    }

    @Override
    public void updateDoctor(Doctor oldDoctor, Doctor newDoctor) {
        int index = indexOfDoctor(oldDoctor);
        for (Doctor existing : doctors)
            if (existing.getID() != oldDoctor.getID() && existing.getID() == newDoctor.getID())
                throw new IllegalArgumentException("Duplicate doctor ID " + newDoctor.getID());

        for (Schedule s : doctors.get(index).getSchedule())   // keep the existing working hours
            newDoctor.addSchedule(s);

        doctors.set(index, newDoctor);
        saveDoctors();
    }

    @Override
    public void removeDoctor(Doctor d) {
        doctors.remove(indexOfDoctor(d));
        saveDoctors();
    }

    @Override
    public ArrayList<Doctor> searchDoctors(String text) {
        String q = text.trim().toLowerCase();
        ArrayList<Doctor> results = new ArrayList<>();
        for (Doctor d : doctors)
            if (d.getName().toLowerCase().contains(q)
                    || d.getDepartment().getName().toLowerCase().contains(q))
                results.add(d);
        return results;
    }

    // ───── schedules ─────

    @Override
    public void addSchedule(Doctor d, Schedule s) {
        Doctor doctor = doctors.get(indexOfDoctor(d));
        doctor.addSchedule(s);                 // Doctor checks for overlapping hours
        saveDoctors();
    }

    @Override
    public void removeSchedule(Doctor d, Schedule s) {
        if (s == null) throw new IllegalArgumentException("Select a working day first");
        Doctor doctor = doctors.get(indexOfDoctor(d));
        doctor.getSchedule().remove(s);
        saveDoctors();
    }

    // ───── departments ─────

    @Override
    public ArrayList<Department> getAllDepartments() {
        return departments;
    }

    @Override
    public Department addDepartment(String name) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Department name cannot be empty");
        for (Department dep : departments)
            if (dep.getName().equalsIgnoreCase(name.trim()))
                throw new IllegalArgumentException("Department " + name.trim() + " already exists");

        int maxId = 0;
        for (Department dep : departments) maxId = Math.max(maxId, dep.getID());

        Department dep = new Department(maxId + 1, name.trim());
        departments.add(dep);
        saveDepartments();
        return dep;
    }

    @Override
    public void removeDepartment(Department dep) {
        if (dep == null) throw new IllegalArgumentException("Select a department first");
        for (Doctor d : doctors)
            if (d.getDepartment().getID() == dep.getID())
                throw new IllegalArgumentException("Can't remove " + dep.getName() + ": it still has doctors");
        departments.removeIf(x -> x.getID() == dep.getID());
        saveDepartments();
    }

    // ───── helpers ─────

    private int indexOfDoctor(Doctor d) {             // find by ID, not by object
        if (d == null) throw new IllegalArgumentException("Select a doctor first");
        for (int i = 0; i < doctors.size(); i++)
            if (doctors.get(i).getID() == d.getID()) return i;
        throw new IllegalArgumentException("Doctor not found");
    }

    private void saveDoctors() {
        new DoctorWriteAdapter().writeEntities(doctors, DOCTORS_FILE);
        new ScheduleWriteAdapter().writeEntities(doctors, SCHEDULES_FILE);
    }

    private void saveDepartments() {
        new DepartmentWriteAdapter().writeEntities(departments, DEPARTMENTS_FILE);
    }
}