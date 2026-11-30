public class InventoryMenu {

    DataStore store;
    InputHelper input;
    AuthService auth;

    public InventoryMenu(DataStore store, InputHelper input, AuthService auth) {
        this.store = store;
        this.input = input;
        this.auth = auth;
    }

    public void show() {
        boolean back = false;
        while (!back) {
            System.out.println("\n=== Inventory ===");
            System.out.println("1. View all products");
            System.out.println("2. Search product by ID");
            System.out.println("3. Add product");
            System.out.println("4. Update product");
            System.out.println("5. Remove product (owner only)");
            System.out.println("0. Back");

            int choice = input.readIntInRange("Choice: ", 0, 5);
            switch (choice) {
                case 1: display(store.products); break;
                case 2: searchScreen(); break;
                case 3: addProduct(); break;
                case 4: updateProduct(); break;
                case 5: removeProduct(); break;
                case 0: back = true; break;
            }
        }
    }

    public static void display(Product[] s) {
        int shown = 0;
        System.out.println(Product.tableHeader());
        for (int i = 0; i < s.length; i++) {
            if (s[i] != null) {
                System.out.println(s[i]);
                shown++;
            }
        }
        System.out.println("Total: " + shown + " product(s)");
    }

    public int searchById(String id) {
        return searchRecursive(store.products, store.productCount, id, 0);
    }

    public static int searchRecursive(Product[] arr, int count, String id, int index) {
        if (index < 0 || count > arr.length)
            return -1;
        if (index >= count)
            return -1;
        if (arr[index].id.equalsIgnoreCase(id))
            return index;
        return searchRecursive(arr, count, id, index + 1);
    }

    private void searchScreen() {
        String id = readProductId("Product ID: ");
        int index = searchById(id);
        if (index == -1)
            System.out.println("No product with that ID.");
        else
            store.products[index].displayInfo();
    }

    private void addProduct() {
        if (store.productCount == store.products.length) {
            System.out.println("The product list is full.");
            return;
        }

        System.out.println("\n--- Add product ---");
        String id = readNewProductId();
        String name = input.readText("Name: ");
        String description = input.readText("Description: ");
        double price = input.readPositiveDouble("Price (EGP): ");
        int quantity = input.readNonNegativeInt("Quantity in stock: ");
        int minLevel = input.readNonNegativeInt("Minimum stock level: ");
        String supplierName = input.readText("Supplier name: ");
        String supplierPhone = input.readPhone("Supplier phone: ");

        Product p = new Product(id, name, description, price, quantity, minLevel,
                supplierName, supplierPhone);

        store.addProduct(p);
        store.save();
        System.out.println("Product " + id + " added.");

        if (p.isLowStock())
            System.out.println("Note: this product is already at or below its minimum level.");
    }

    private String readProductId(String prompt) {
        while (true) {
            String id = input.readLine(prompt).toUpperCase();

            if (id.length() >= 1 && id.length() <= 10 && InputHelper.allLettersDigitsOr('-', id))
                return id;

            System.out.println("Product ID must be 1 to 10 letters, numbers or -.");
        }
    }

    private String readNewProductId() {
        while (true) {
            String id = readProductId("Product ID (e.g. BAG001): ");

            if (searchById(id) == -1)
                return id;

            System.out.println("That product ID already exists. Choose another.");
        }
    }

    private void updateProduct() {
        String id = readProductId("ID of the product to update: ");
        int index = searchById(id);

        if (index == -1) {
            System.out.println("No product with that ID.");
            return;
        }

        Product p = store.products[index];

        boolean done = false;
        while (!done) {
            System.out.println();
            p.displayInfo();
            System.out.println("\nWhat do you want to change?");
            System.out.println("1. Name");
            System.out.println("2. Description");
            System.out.println("3. Price");
            System.out.println("4. Quantity");
            System.out.println("5. Minimum stock level");
            System.out.println("6. Supplier name and phone");
            System.out.println("0. Done");

            int choice = input.readIntInRange("Choice: ", 0, 6);

            switch (choice) {
                case 1: p.name = input.readText("New name: "); break;
                case 2: p.description = input.readText("New description: "); break;
                case 3: p.price = input.readPositiveDouble("New price (EGP): "); break;
                case 4: p.quantity = input.readNonNegativeInt("New quantity: "); break;
                case 5: p.minLevel = input.readNonNegativeInt("New minimum level: "); break;
                case 6:
                    p.supplierName = input.readText("New supplier name: ");
                    p.supplierPhone = input.readPhone("New supplier phone: ");
                    break;
                case 0: done = true; break;
            }

            if (choice != 0) {
                store.save();
                System.out.println("Saved.");
            }
        }
    }

    private void removeProduct() {
        if (!auth.isOwner()) {
            System.out.println("Access denied: only the owner can remove products.");
            return;
        }

        String id = readProductId("ID of the product to remove: ");
        int index = searchById(id);

        if (index == -1) {
            System.out.println("No product with that ID.");
            return;
        }

        store.products[index].displayInfo();

        if (store.hasOpenOrder(id))
            System.out.println("Warning: this product has an open supplier order.");

        if (input.readYesNo("Remove this product?")) {
            store.removeProduct(index);
            store.save();
            System.out.println("Product removed.");
        } else {
            System.out.println("Cancelled.");
        }
    }
}