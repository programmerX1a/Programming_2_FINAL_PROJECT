package GUI;

import exception.UnauthorizedAccessException;
import java.util.ArrayList;
import modules.Permissions;
import modules.Session;
import modules.User;

public class UserServiceProxy implements UserService {
    private final UserService real;
    private final Session session;

    public UserServiceProxy(UserService real, Session session) {
        this.real = real;
        this.session = session;
    }

    private void require() {
        session.can(Permissions.MANAGE_USERS);
    }

    // even viewing users needs MANAGE_USERS, because the table shows passwords
    @Override public ArrayList<User> getAll()              { require(); return real.getAll(); }
    @Override public ArrayList<User> search(String text)   { require(); return real.search(text); }

    @Override public User add(String n, String p, String r)             { require(); session.log("added user "+ n); return real.add(n, p, r); }
    @Override public void update(User u, String n, String p, String r)  { require(); real.update(u, n, p, r); session.log("updated user "+ u.getName());}
    @Override public void remove(User u)                                { require(); real.remove(u); session.log("removed user "+ u.getName()); }
}