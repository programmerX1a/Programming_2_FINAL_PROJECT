package FileUtil;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Map;
import modules.Medicine;

public class MedicineAdapter implements ReaderAdapter<Medicine> {

    @Override
    public ArrayList<Medicine> getEntities(String path) {
        try {
            ArrayList<Medicine> medicines = new ArrayList<>();
            for (Map<String, String> row : Reader.read(path)) {
                medicines.add(new Medicine(
                        Integer.parseInt(row.get("id")),
                        row.get("name"),
                        Double.parseDouble(row.get("unit_price")),
                        Integer.parseInt(row.get("quantity"))));
            }
            return medicines;
        } catch (FileNotFoundException ex) {
            throw new IllegalStateException("Medicines file not found: " + path, ex);
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException(path + " contains invalid data: " + ex.getMessage(), ex);
        }
    }
}