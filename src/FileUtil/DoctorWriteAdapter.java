package FileUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import modules.Doctor;

public class DoctorWriteAdapter implements WriterAdapter<Doctor> {
    public DoctorWriteAdapter() {
    }

    @Override
    public void writeEntities(ArrayList<Doctor> doctors, String file) {
        ArrayList<Map<String, String>> info = new ArrayList<>();
        for (Doctor doctor : doctors) {
            Map<String, String> data = new LinkedHashMap<>();
            data.put("id", Integer.toString(doctor.getID()));
            data.put("name", doctor.getName());
            data.put("fee", Double.toString(doctor.getFee()));
            data.put("department_id", Integer.toString(doctor.getDepartment().getID()));
            info.add(data);
        }
        try {
            Writer.write(info, file);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not save " + file, ex);
        }
    }
}