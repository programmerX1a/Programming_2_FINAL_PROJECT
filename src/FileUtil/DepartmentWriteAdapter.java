package FileUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import modules.Department;

public class DepartmentWriteAdapter implements WriterAdapter<Department> {
    public DepartmentWriteAdapter() {
    }

    @Override
    public void writeEntities(ArrayList<Department> departments, String file) {
        ArrayList<Map<String, String>> info = new ArrayList<>();
        for (Department department : departments) {
            Map<String, String> data = new LinkedHashMap<>();
            data.put("id", Integer.toString(department.getID()));
            data.put("name", department.getName());
            info.add(data);
        }
        try {
            Writer.write(info, file);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not save " + file, ex);
        }
    }
}