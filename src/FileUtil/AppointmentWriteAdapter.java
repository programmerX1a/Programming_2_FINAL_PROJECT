package FileUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import modules.Appointment;

public class AppointmentWriteAdapter implements WriterAdapter<Appointment> {
    public AppointmentWriteAdapter() {
    }

    @Override
    public void writeEntities(ArrayList<Appointment> appointments, String file) {
        ArrayList<Map<String, String>> info = new ArrayList<>();
        for (Appointment a : appointments) {
            Map<String, String> data = new LinkedHashMap<>();
            data.put("id", Integer.toString(a.getID()));
            data.put("patient_id", Integer.toString(a.getPatient().getID()));
            data.put("doctor_id", Integer.toString(a.getDoctor().getID()));
            data.put("date", a.getDate().toString());      // 2026-12-20
            data.put("time", a.getTime().toString());      // 10:30
            data.put("status", a.getStatus().name());      // BOOKED
            info.add(data);
        }
        try {
            Writer.write(info, file);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not save " + file, ex);
        }
    }
}