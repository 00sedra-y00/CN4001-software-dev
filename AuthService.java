// Task 1 (Sedra): the login rules - registration, checking passwords,
// locking the account after 3 wrong tries, and logout.
public class AuthService {

    DataStore store;
    User currentUser;     // null when nobody is logged in

    public AuthService(DataStore store) {
        this.store = store;
        this.currentUser = null;
    }

    // ---------- checks (each returns an error message, or null if OK) ----------

    public String checkUsername(String username) {
        // length first: this also keeps the recursion short (Lecture 8, rule 3)
        if (username.length() < 3 || username.length() > 20)
            return "Username must be 3 to 20 characters.";

        if (!InputHelper.allLettersDigitsOr('_', username))
            return "Username can only use letters, numbers and _.";

        if (findUser(username) != null)
            return "That username is already taken.";

        return null;
    }

    public String checkPassword(String password) {
        if (password.length() < 8)
            return "Password must be at least 8 characters.";
        if (password.length() > 64)
            return "Password must be at most 64 characters.";

        // recursive String checks from InputHelper (Lecture 8: occurs)
        if (InputHelper.occurs(' ', password))
            return "Password cannot contain spaces.";
        if (!InputHelper.hasLetter(password) || !InputHelper.hasDigit(password))
            return "Password must contain at least one letter and one number.";

        return null;
    }

    // ---------- registration ----------

    // the very first account is always the Owner
    public String registerFirstOwner(String username, String password) {
        if (store.userCount > 0)
            return "The owner account already exists.";
        return addUser(username, password, "OWNER");
    }

    // after that, only a logged-in Owner can add users
    public String registerUser(String username, String password, String role) {
        if (!isOwner())
            return "Only the owner can add new users.";
        return addUser(username, password, role);
    }

    private String addUser(String username, String password, String role) {
        String error = checkUsername(username);
        if (error != null)
            return error;

        error = checkPassword(password);
        if (error != null)
            return error;

        String salt = PasswordUtil.newSalt();
        String hash = PasswordUtil.hash(password, salt);
        User u = new User(username, hash, salt, role);

        if (!store.addUser(u))
            return "The user list is full.";
        return null;
    }

    // ---------- login / logout ----------

    // returns null if the login worked, otherwise a safe message to show
    public String login(String username, String password) {
        User u = findUser(username);

        // same message for a wrong username or a wrong password
        if (u == null)
            return "Invalid username or password.";

        if (u.isLocked())
            return "Too many failed attempts. Try again in " + u.minutesLeft() + " minute(s).";

        if (!PasswordUtil.matches(password, u.salt, u.passwordHash)) {
            u.failedAttempts++;
            if (u.failedAttempts >= 3) {
                u.lockedUntil = System.currentTimeMillis() + 15 * 60 * 1000;   // 15 minutes
                u.failedAttempts = 0;
                return "Too many failed attempts. Account locked for 15 minutes.";
            }
            return "Invalid username or password.";
        }

        u.failedAttempts = 0;
        u.lockedUntil = 0;
        currentUser = u;
        return null;
    }

    public void logout() {
        currentUser = null;
    }

    public boolean isOwner() {
        return currentUser != null && currentUser.isOwner();
    }

    public User findUser(String username) {
        for (int i = 0; i < store.userCount; i++) {
            if (store.users[i].username.equalsIgnoreCase(username))
                return store.users[i];
        }
        return null;
    }
}
