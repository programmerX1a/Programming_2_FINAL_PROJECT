package FileUtil;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Map;
import modules.*;


public class UserAdapter implements ReaderAdapter<User> {

    @Override
    public ArrayList<User> getEntities(String path) {
        try {
            ArrayList<User> users = new ArrayList<>();
            for (Map<String, String> row : Reader.read(path)) {
                String username = row.get("username");
                if (username == null) continue;

                users.add(new User(username, row.get("password"), Role.byName(row.get("role"))));
            }
            return users;
        } catch (FileNotFoundException ex) {
            throw new IllegalStateException("Users file not found: " + path, ex);
        } catch (IllegalArgumentException ex) {          // unknown role, missing password…
            throw new IllegalStateException(path + " contains invalid data: " + ex.getMessage(), ex);
        }
    }

    public User getUser(String name, ArrayList<User> users) {
        for (User user : users)
            if (user.getName().equals(name)) return user;
        return null;
    }
}