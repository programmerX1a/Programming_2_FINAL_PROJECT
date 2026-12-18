package GUI;

import FileUtil.UserAdapter;
import FileUtil.UserWriteAdapter;
import java.util.ArrayList;
import modules.*;


public class UserServiceImplementation implements UserService {
    private static final String FILE = "users.txt";
    private final ArrayList<User> users;
    private final Session session;                 // to know who is logged in

    public UserServiceImplementation(Session session) {
        this.session = session;
        this.users = new UserAdapter().getEntities(FILE);
    }

    @Override
    public ArrayList<User> getAll() { return users; }

    @Override
    public ArrayList<User> search(String text) {
        String q = text.trim().toLowerCase();
        ArrayList<User> result = new ArrayList<>();
        for (User u : users)
            if (u.getName().toLowerCase().contains(q) || u.getRole().getRole().toLowerCase().contains(q))
                result.add(u);
        return result;
    }

    @Override
    public User add(String name, String password, String roleName) {
        checkText(name, "Username");
        checkText(password, "Password");
        checkUniqueName(name, null);

        User u = new User(name.trim(), password, Role.byName(roleName));   // byName rejects unknown roles
        u.setPassword(password);                                             // runs the password rule
        users.add(u);
        save();
        return u;
    }

    @Override
    public void update(User user, String name, String password, String roleName) {
        if (user == null) throw new IllegalArgumentException("Select a user first");
        checkText(name, "Username");
        checkText(password, "Password");
        checkUniqueName(name, user);

        boolean losingAdmin = isAdmin(user) && !"ADMIN".equalsIgnoreCase(roleName);
        if (losingAdmin && adminCount() == 1)
            throw new IllegalArgumentException("There must be at least one ADMIN");
        if (losingAdmin && isLoggedIn(user))
            throw new IllegalArgumentException("You can't remove your own ADMIN role");

        user.setName(name);
        user.setPassword(password);
        user.setRole(Role.byName(roleName));
        save();
    }

    @Override
    public void remove(User user) {
        if (user == null) throw new IllegalArgumentException("Select a user first");
        if (isLoggedIn(user)) throw new IllegalArgumentException("You can't remove the account you're logged in with");
        if (isAdmin(user) && adminCount() == 1) throw new IllegalArgumentException("There must be at least one ADMIN");
        users.remove(user);
        save();
    }

    // ───── helpers ─────

    private void checkText(String text, String field) {
        if (text == null || text.isBlank()) throw new IllegalArgumentException(field + " cannot be empty");
        if (text.contains(",")) throw new IllegalArgumentException(field + " cannot contain commas");
    }

    private void checkUniqueName(String name, User except) {
        for (User u : users)
            if (u != except && u.getName().equalsIgnoreCase(name.trim()))
                throw new IllegalArgumentException("Username " + name.trim() + " is already taken");
    }

    private boolean isAdmin(User u) { return "ADMIN".equalsIgnoreCase(u.getRole().getRole()); }

    private int adminCount() {
        int n = 0;
        for (User u : users) if (isAdmin(u)) n++;
        return n;
    }

    private boolean isLoggedIn(User u) {
        return session.getUser() != null && session.getUser().getName().equalsIgnoreCase(u.getName());
    }

    private void save() { new UserWriteAdapter().writeEntities(users, FILE); }
}