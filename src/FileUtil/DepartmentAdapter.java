package FileUtil;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Map;
import modules.Department;

public class DepartmentAdapter implements ReaderAdapter<Department> {

    @Override
    public ArrayList<Department> getEntities(String path) {
        try {
            ArrayList<Department> departments = new ArrayList<>();
            for (Map<String, String> row : Reader.read(path)) {
                int id      = Integer.parseInt(row.get("id"));
                String name = row.get("name");
                departments.add(new Department(id, name));
            }
            return departments;
        } catch (FileNotFoundException ex) {
            throw new IllegalStateException("Departments file not found: " + path, ex);
        } catch (NumberFormatException ex) {
            throw new IllegalStateException(path + " contains an invalid number: " + ex.getMessage(), ex);
        }
    }

    public Department findById(int id, ArrayList<Department> departments) {
        for (Department d : departments)
            if (d.getID() == id) return d;
        return null;
    }
}