package GUI;

import java.util.ArrayList;
import modules.Department;
import modules.Doctor;
import modules.Schedule;

public interface DoctorService {
    ArrayList<Doctor> getAllDoctors();
    void addDoctor(Doctor d);
    void updateDoctor(Doctor oldDoctor, Doctor newDoctor);
    void removeDoctor(Doctor d);
    ArrayList<Doctor> searchDoctors(String text);

    void addSchedule(Doctor d, Schedule s);
    void removeSchedule(Doctor d, Schedule s);

    ArrayList<Department> getAllDepartments();
    Department addDepartment(String name);
    void removeDepartment(Department dep);
}