package FileUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import modules.QueueEntry;

public class QueueWriteAdapter implements WriterAdapter<QueueEntry> {
    public QueueWriteAdapter() {
    }

    @Override
    public void writeEntities(ArrayList<QueueEntry> entries, String file) {
        ArrayList<Map<String, String>> info = new ArrayList<>();
        for (QueueEntry e : entries) {
            Map<String, String> data = new LinkedHashMap<>();
            data.put("token", Integer.toString(e.getToken()));
            data.put("appointment_id", Integer.toString(e.getAppointment().getID()));
            data.put("priority", e.getPriority().name());
            data.put("check_in_time", e.getCheckInTime().toString());
            data.put("called", Boolean.toString(e.isCalled()));
            info.add(data);
        }
        try {
            Writer.write(info, file);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not save " + file, ex);
        }
    }
}