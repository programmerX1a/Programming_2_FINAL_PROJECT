package FileUtil;

import java.io.FileNotFoundException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Map;
import modules.*;

public class QueueAdapter implements ReaderAdapter<QueueEntry> {
    private final ArrayList<Appointment> appointments;

    public QueueAdapter(ArrayList<Appointment> appointments) {
        this.appointments = appointments;
    }

    @Override
    public ArrayList<QueueEntry> getEntities(String path) {
        try {
            ArrayList<QueueEntry> entries = new ArrayList<>();
            for (Map<String, String> row : Reader.read(path)) {
                int appointmentId = Integer.parseInt(row.get("appointment_id"));

                Appointment appointment = null;
                for (Appointment a : appointments)
                    if (a.getID() == appointmentId) appointment = a;
                if (appointment == null) continue;          // appointment no longer exists: skip

                entries.add(new QueueEntry(
                        Integer.parseInt(row.get("token")),
                        appointment,
                        Priority.valueOf(row.get("priority")),
                        LocalDateTime.parse(row.get("check_in_time")),
                        Boolean.parseBoolean(row.get("called"))));
            }
            return entries;
        } catch (FileNotFoundException ex) {
            throw new IllegalStateException("Queue file not found: " + path, ex);
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException(path + " contains invalid data: " + ex.getMessage(), ex);
        }
    }
}