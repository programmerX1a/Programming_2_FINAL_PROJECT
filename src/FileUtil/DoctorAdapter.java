package FileUtil;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Map;
import modules.Department;
import modules.Doctor;
import modules.Schedule;

public class DoctorAdapter implements ReaderAdapter<Doctor> {
    private final String departmentsPath;
    private final String schedulesPath;
    private final DepartmentAdapter departmentAdapter = new DepartmentAdapter();
    private final ScheduleAdapter scheduleAdapter = new ScheduleAdapter();

    public DoctorAdapter(String departmentsPath, String schedulesPath) {
        this.departmentsPath = departmentsPath;
        this.schedulesPath = schedulesPath;
    }

    @Override
    public ArrayList<Doctor> getEntities(String path) {
        ArrayList<Department> departments = departmentAdapter.getEntities(departmentsPath);
        Map<Integer, ArrayList<Schedule>> schedules = scheduleAdapter.getByDoctor(schedulesPath);

        try {
            ArrayList<Doctor> doctors = new ArrayList<>();
            for (Map<String, String> row : Reader.read(path)) {
                int id           = Integer.parseInt(row.get("id"));
                String name      = row.get("name");
                double fee       = Double.parseDouble(row.get("fee"));
                int departmentId = Integer.parseInt(row.get("department_id"));

                Department department = departmentAdapter.findById(departmentId, departments);
                if (department == null)
                    throw new IllegalStateException(path + ": doctor " + id + " has unknown department " + departmentId);

                Doctor d = new Doctor(id, department, name, fee,new ArrayList<Schedule>());
                for (Schedule s : schedules.getOrDefault(id, new ArrayList<>()))
                    d.addSchedule(s);

                doctors.add(d);
            }
            return doctors;
        } catch (FileNotFoundException ex) {
            throw new IllegalStateException("Doctors file not found: " + path, ex);
        } catch (NumberFormatException ex) {
            throw new IllegalStateException(path + " contains an invalid number: " + ex.getMessage(), ex);
        }
    }

    public Doctor findById(int id, ArrayList<Doctor> doctors) {
        for (Doctor d : doctors)
            if (d.getID() == id) return d;
        return null;
    }
}