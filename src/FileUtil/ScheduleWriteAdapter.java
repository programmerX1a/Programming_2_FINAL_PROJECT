package FileUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import modules.Doctor;
import modules.Schedule;

public class ScheduleWriteAdapter implements WriterAdapter<Doctor> {
    public ScheduleWriteAdapter() {
    }

    @Override
    public void writeEntities(ArrayList<Doctor> doctors, String file) {
        ArrayList<Map<String, String>> info = new ArrayList<>();
        int rowId = 1;
        for (Doctor doctor : doctors) {
            for (Schedule schedule : doctor.getSchedule()) {
                Map<String, String> data = new LinkedHashMap<>();
                data.put("id", Integer.toString(rowId++));
                data.put("doctor_id", Integer.toString(doctor.getID()));
                data.put("day", schedule.getDay().name());
                data.put("start", Integer.toString(schedule.getHours().getStart()));
                data.put("end", Integer.toString(schedule.getHours().getEnd()));
                info.add(data);
            }
        }
        try {
            Writer.write(info, file);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not save " + file, ex);
        }
    }
}