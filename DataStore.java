import java.io.File;
import java.io.PrintWriter;
import java.util.Scanner;


public class DataStore {

    // arrays of objects: empty slots are null (Lecture 11)
    User[] users = new User[20];
    int userCount = 0;

    Product[] products = new Product[100];
    int productCount = 0;

    PurchaseOrder[] orders = new PurchaseOrder[200];
    int orderCount = 0;

   

   
    public boolean addUser(User u) {
        if (userCount == users.length)
            return false;
        users[userCount] = u;
        userCount++;
        return true;
    }

    public boolean addProduct(Product p) {
        if (productCount == products.length)
            return false;
        products[productCount] = p;
        productCount++;
        return true;
    }

    public boolean addOrder(PurchaseOrder o) {
        if (orderCount == orders.length)
            return false;
        orders[orderCount] = o;
        orderCount++;
        return true;
    }

   
    public void removeProduct(int index) {
        for (int i = index; i < productCount - 1; i++)
            products[i] = products[i + 1];
        products[productCount - 1] = null;
        productCount--;
    }

    public int findProductIndex(String id) {
        for (int i = 0; i < productCount; i++) {
            if (products[i].id.equalsIgnoreCase(id))
                return i;
        }
        return -1;
    }

    public Product findProduct(String id) {
        int index = findProductIndex(id);
        if (index == -1)
            return null;
        return products[index];
    }

    public boolean hasOpenOrder(String productId) {
        for (int i = 0; i < orderCount; i++) {
            if (orders[i].productId.equalsIgnoreCase(productId) && orders[i].isOpen())
                return true;
        }
        return false;
    }

   
    public int nextOrderId() {
        int max = 0;
        for (int i = 0; i < orderCount; i++) {
            if (orders[i].orderId > max)
                max = orders[i].orderId;
        }
        return max + 1;
    }

   

    public void load() {
        loadUsers();
        loadOrders();
        boolean firstRun = !new File("data/products.txt").exists();
        loadProducts();
        if (firstRun) {
            addSampleProducts();
            save();
        }
    }

    private void loadUsers() {
        File file = new File("data/users.txt");
        if (!file.exists())
            return;
        try {
            Scanner reader = new Scanner(file);
            while (reader.hasNextLine()) {
                String[] f = reader.nextLine().split("\\|", -1);
                if (f.length == 6) {
                    User u = new User(f[0], f[1], f[2], f[3]);
                    u.failedAttempts = Integer.parseInt(f[4]);
                    u.lockedUntil = Long.parseLong(f[5]);
                    addUser(u);
                }
            }
            reader.close();
        } catch (Exception e) {
            // safe message: no file paths or technical details
            System.out.println("Some saved users could not be read.");
        }
    }

    private void loadProducts() {
        File file = new File("data/products.txt");
        if (!file.exists())
            return;
        try {
            Scanner reader = new Scanner(file);
            while (reader.hasNextLine()) {
                String[] f = reader.nextLine().split("\\|", -1);
                if (f.length == 8) {
                    addProduct(new Product(f[0], f[1], f[2], Double.parseDouble(f[3]),
                            Integer.parseInt(f[4]), Integer.parseInt(f[5]), f[6], f[7]));
                }
            }
            reader.close();
        } catch (Exception e) {
            System.out.println("Some saved products could not be read.");
        }
    }

    private void loadOrders() {
        File file = new File("data/orders.txt");
        if (!file.exists())
            return;
        try {
            Scanner reader = new Scanner(file);
            while (reader.hasNextLine()) {
                String[] f = reader.nextLine().split("\\|", -1);
                if (f.length == 5) {
                    addOrder(new PurchaseOrder(Integer.parseInt(f[0]), f[1],
                            Integer.parseInt(f[2]), f[3], f[4]));
                }
            }
            reader.close();
        } catch (Exception e) {
            System.out.println("Some saved orders could not be read.");
        }
    }



    public void save() {
        new File("data").mkdirs();
        try {
            PrintWriter out = new PrintWriter("data/users.txt");
            for (int i = 0; i < userCount; i++) {
                User u = users[i];
                out.println(u.username + "|" + u.passwordHash + "|" + u.salt + "|"
                        + u.role + "|" + u.failedAttempts + "|" + u.lockedUntil);
            }
            out.close();

            out = new PrintWriter("data/products.txt");
            for (int i = 0; i < productCount; i++) {
                Product p = products[i];
                out.println(p.id + "|" + p.name + "|" + p.description + "|" + p.price + "|"
                        + p.quantity + "|" + p.minLevel + "|" + p.supplierName + "|" + p.supplierPhone);
            }
            out.close();

            out = new PrintWriter("data/orders.txt");
            for (int i = 0; i < orderCount; i++) {
                PurchaseOrder o = orders[i];
                out.println(o.orderId + "|" + o.productId + "|" + o.quantity + "|"
                        + o.status + "|" + o.createdBy);
            }
            out.close();
        } catch (Exception e) {
            System.out.println("Could not save the data.");
        }
    }

   

    private void addSampleProducts() {
        addProduct(new Product("BAG001", "Classic Tote Bag", "Black canvas tote",
                450, 12, 5, "Cairo Leather Co", "01012345678"));
        addProduct(new Product("BAG002", "Mini Crossbody", "Beige leather, gold chain",
                650, 3, 5, "Cairo Leather Co", "01012345678"));
        addProduct(new Product("BAG003", "Beach Straw Bag", "Handmade straw bag",
                380, 0, 4, "Alex Crafts", "01198765432"));
        addProduct(new Product("BAG004", "Laptop Backpack", "Grey, fits 15 inch laptop",
                900, 8, 3, "Alex Crafts", "01198765432"));
    }
}
