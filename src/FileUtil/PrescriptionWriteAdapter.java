package FileUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import modules.Prescription;
import modules.PrescriptionItem;

public class PrescriptionWriteAdapter implements WriterAdapter<Prescription> {
    private static final String ITEMS_FILE = "prescription_items.txt";

    @Override
    public void writeEntities(ArrayList<Prescription> prescriptions, String file) {
        ArrayList<Map<String, String>> rows = new ArrayList<>();
        ArrayList<Map<String, String>> itemRows = new ArrayList<>();

        for (Prescription p : prescriptions) {
            Map<String, String> data = new LinkedHashMap<>();
            data.put("id", Integer.toString(p.getID()));
            data.put("appointment_id", Integer.toString(p.getAppointment().getID()));
            data.put("status", p.getStatus().name());
            rows.add(data);

            for (PrescriptionItem item : p.getItems()) {
                Map<String, String> i = new LinkedHashMap<>();
                i.put("prescription_id", Integer.toString(p.getID()));
                i.put("medicine_id", Integer.toString(item.getMedicine().getID()));
                i.put("quantity", Integer.toString(item.getQuantity()));
                i.put("dispensed", Integer.toString(item.getDispensed()));
                i.put("instructions", item.getInstructions());
                itemRows.add(i);
            }
        }
        try {
            Writer.write(rows, file);
            Writer.write(itemRows, ITEMS_FILE);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not save prescriptions", ex);
        }
    }
}