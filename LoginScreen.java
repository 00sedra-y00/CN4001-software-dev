
public class LoginScreen {

    AuthService auth;
    DataStore store;
    InputHelper input;

    public LoginScreen(AuthService auth, DataStore store, InputHelper input) {
        this.auth = auth;
        this.store = store;
        this.input = input;
    }

    
    public void firstTimeSetup() {
        System.out.println("=== OneSalt first-time setup ===");
        System.out.println("No accounts yet. Create the OWNER account.");

        String error = "start";
        while (error != null) {           
            String username = readNewUsername("New owner username: ");
            String password = readNewPassword();
            error = auth.registerFirstOwner(username, password);
            if (error != null)
                System.out.println("Error: " + error);
        }
        store.save();
        System.out.println("Owner account created. Please log in.\n");
    }

    
    public boolean loginLoop() {
        System.out.println("=== OneSalt Login ===  (type 0 as username to exit)");
        while (true) {
            String username = input.readLine("Username: ");
            if (username.equals("0"))
                return false;

            String password = input.readLine("Password: ");
            String error = auth.login(username, password);
            store.save();          

            if (error == null) {
                System.out.println("Welcome, " + auth.currentUser.username
                        + " (" + auth.currentUser.role + ")\n");
                return true;
            }
            System.out.println(error + "\n");
        }
    }

    
    public void addUserScreen() {
        if (!auth.isOwner()) {
            System.out.println("Access denied: only the owner can add users.");
            return;
        }

        System.out.println("=== Add new user ===");
        String username = readNewUsername("New username: ");
        String password = readNewPassword();

        String role;
        int choice = input.readIntInRange("Role (1 = OWNER, 2 = MANAGER): ", 1, 2);
        if (choice == 1)
            role = "OWNER";
        else
            role = "MANAGER";

        String error = auth.registerUser(username, password, role);
        if (error == null) {
            store.save();
            System.out.println("User '" + username + "' added as " + role + ".");
        } else {
            System.out.println("Error: " + error);
        }
    }

    public void logout() {
        auth.logout();
        System.out.println("You have been logged out.\n");
    }

    

    private String readNewUsername(String prompt) {
        System.out.println("Username rules: 3 to 20 letters, numbers or _.");
        while (true) {
            String username = input.readLine(prompt);
            String error = auth.checkUsername(username);
            if (error == null)
                return username;
            System.out.println(error);
        }
    }

    private String readNewPassword() {
        System.out.println("Password rules: 8 to 64 characters, at least one letter and one number, no spaces.");
        while (true) {
            String first = input.readLine("Password: ");
            String error = auth.checkPassword(first);
            if (error != null) {
                System.out.println(error);
                continue;
            }
            String second = input.readLine("Confirm password: ");
            if (first.equals(second))
                return first;
            System.out.println("Passwords do not match. Try again.");
        }
    }
}
