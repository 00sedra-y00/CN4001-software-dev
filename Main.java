
public class Main {

    public static void main(String[] args) {

        InputHelper input = new InputHelper();
        DataStore store = new DataStore();
        store.load();

        AuthService auth = new AuthService(store);
        LoginScreen login = new LoginScreen(auth, store, input);
        InventoryMenu inventoryMenu = new InventoryMenu(store, input, auth);
        OrderMenu orderMenu = new OrderMenu(store, input, auth);
        Dashboard dashboard = new Dashboard(store);

        System.out.println("=====================================");
        System.out.println("   OneSalt Inventory & Supplier App");
        System.out.println("=====================================\n");

        if (store.userCount == 0)
            login.firstTimeSetup();

        boolean running = true;
        while (running && login.loginLoop()) {
            int low = dashboard.countLowStock();
            if (low > 0)
                System.out.println("ALERT: " + low + " product(s) are at or below their minimum stock level.");

            running = mainMenu(input, auth, login, inventoryMenu, orderMenu, dashboard);
        }

        store.save();
        System.out.println("Goodbye.");
    }

    
    public static boolean mainMenu(InputHelper input, AuthService auth, LoginScreen login,
                                   InventoryMenu inventoryMenu, OrderMenu orderMenu,
                                   Dashboard dashboard) {
        while (true) {
            System.out.println("\n=== Main Menu (" + auth.currentUser.username
                    + " - " + auth.currentUser.role + ") ===");
            System.out.println("1. Inventory");
            System.out.println("2. Stock alerts & supplier orders");
            System.out.println("3. Dashboard");
            if (auth.isOwner())
                System.out.println("4. Add user (owner only)");
            System.out.println("5. Logout");
            System.out.println("0. Exit");

            int choice = input.readIntInRange("Choice: ", 0, 5);
            switch (choice) {
                case 1:
                    inventoryMenu.show();
                    break;
                case 2:
                    orderMenu.show();
                    break;
                case 3:
                    dashboard.show();
                    break;
                case 4:
                    if (auth.isOwner())
                        login.addUserScreen();
                    else
                        System.out.println("Invalid choice.");
                    break;
                case 5:
                    login.logout();
                    return true;
                case 0:
                    auth.logout();
                    return false;
            }
        }
    }
}
