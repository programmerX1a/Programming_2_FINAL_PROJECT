package GUI;

import java.util.ArrayList;
import modules.User;

public interface UserService {
    ArrayList<User> getAll();
    ArrayList<User> search(String text);
    User add(String name, String password, String roleName);
    void update(User user, String name, String password, String roleName);
    void remove(User user);
}