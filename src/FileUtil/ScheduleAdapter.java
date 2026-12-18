package FileUtil;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import modules.Days;
import modules.Hours;
import modules.Schedule;

public class ScheduleAdapter implements ReaderAdapter<Schedule> {

    @Override
    public ArrayList<Schedule> getEntities(String path) {
        ArrayList<Schedule> all = new ArrayList<>();
        for (ArrayList<Schedule> list : getByDoctor(path).values())
            all.addAll(list);
        return all;
    }

    // doctor id → that doctor's working days
    public Map<Integer, ArrayList<Schedule>> getByDoctor(String path) {
        try {
            Map<Integer, ArrayList<Schedule>> result = new HashMap<>();
            for (Map<String, String> row : Reader.read(path)) {
                int doctorId = Integer.parseInt(row.get("doctor_id"));
                Days day     = Days.valueOf(row.get("day").toUpperCase());
                int start    = Integer.parseInt(row.get("start"));
                int end      = Integer.parseInt(row.get("end"));

                result.computeIfAbsent(doctorId, k -> new ArrayList<>())
                      .add(new Schedule(day, new Hours(start, end)));
            }
            return result;
        } catch (FileNotFoundException ex) {
            throw new IllegalStateException("Schedules file not found: " + path, ex);
        } catch (IllegalArgumentException ex) {        
            throw new IllegalStateException(path + " contains invalid data: " + ex.getMessage(), ex);
        }
    }
}