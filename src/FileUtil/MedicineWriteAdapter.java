package FileUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import modules.Medicine;

public class MedicineWriteAdapter implements WriterAdapter<Medicine> {

    @Override
    public void writeEntities(ArrayList<Medicine> medicines, String file) {
        ArrayList<Map<String, String>> info = new ArrayList<>();
        for (Medicine m : medicines) {
            Map<String, String> data = new LinkedHashMap<>();
            data.put("id", Integer.toString(m.getID()));
            data.put("name", m.getName());
            data.put("unit_price", Double.toString(m.getUnitPrice()));
            data.put("quantity", Integer.toString(m.getQuantity()));
            info.add(data);
        }
        try {
            Writer.write(info, file);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not save " + file, ex);
        }
    }
}