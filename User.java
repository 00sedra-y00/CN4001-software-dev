
public class User {


    String username;
    String passwordHash;
    String salt;
    String role;          
    int failedAttempts;
    long lockedUntil;     

    // 2. Constructor
    public User(String username, String passwordHash, String salt, String role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.salt = salt;
        this.role = role;
        this.failedAttempts = 0;
        this.lockedUntil = 0;
    }

    // 3. Methods
    public boolean isOwner() {
        return role.equals("OWNER");
    }

    public boolean isLocked() {
        return System.currentTimeMillis() < lockedUntil;
    }


    public long minutesLeft() {
        long msLeft = lockedUntil - System.currentTimeMillis();
        if (msLeft <= 0)
            return 0;
        return (msLeft + 59999) / 60000;
    }

    public String toString() {
        return "Username:" + username + ", Role:" + role;
    }
}
