package FileUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import modules.User;

public class UserWriteAdapter implements WriterAdapter<User> {

    @Override
    public void writeEntities(ArrayList<User> users, String file) {
        ArrayList<Map<String, String>> info = new ArrayList<>();
        for (User u : users) {
            Map<String, String> data = new LinkedHashMap<>();
            data.put("username", u.getName());
            data.put("password", u.getPassword());
            data.put("role", u.getRole().getRole());
            info.add(data);
        }
        try {
            Writer.write(info, file);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not save " + file, ex);
        }
    }
}