
public class OrderMenu {

    DataStore store;
    InputHelper input;
    AuthService auth;

    public OrderMenu(DataStore store, InputHelper input, AuthService auth) {
        this.store = store;
        this.input = input;
        this.auth = auth;
    }

    public void show() {
        boolean back = false;
        while (!back) {
            System.out.println("\n=== Stock Alerts & Supplier Orders ===");
            System.out.println("1. View stock alerts");
            System.out.println("2. Create orders for all low-stock items");
            System.out.println("3. Create an order for one product");
            System.out.println("4. View all orders");
            System.out.println("5. Approve / reject pending orders (owner only)");
            System.out.println("6. Record a delivery");
            System.out.println("0. Back");

            int choice = input.readIntInRange("Choice: ", 0, 6);
            switch (choice) {
                case 1: viewAlerts(); break;
                case 2: createOrdersForLowStock(); break;
                case 3: createOneOrder(); break;
                case 4: display(store.orders); break;
                case 5: approveOrReject(); break;
                case 6: recordDelivery(); break;
                case 0: back = true; break;
            }
        }
    }

    

    private void viewAlerts() {
        int count = 0;
        for (int i = 0; i < store.productCount; i++) {
            Product p = store.products[i];
            if (p.isLowStock()) {
                if (count == 0)
                    System.out.println(Product.tableHeader());
                if (store.hasOpenOrder(p.id))
                    System.out.println(p + "  (order already open)");
                else
                    System.out.println(p);
                count++;
            }
        }
        if (count == 0)
            System.out.println("All products are above their minimum stock level.");
        else
            System.out.println(count + " product(s) need restocking.");
    }

    

    private void createOrdersForLowStock() {
        int created = 0;
        for (int i = 0; i < store.productCount; i++) {
            Product p = store.products[i];
            if (p.isLowStock() && !store.hasOpenOrder(p.id)) {
                // order enough to reach twice the minimum level (at least 1)
                int amount = p.minLevel * 2 - p.quantity;
                if (amount < 1)
                    amount = 1;
                PurchaseOrder o = newOrder(p.id, amount);
                if (o == null)
                    break;
                System.out.println("Created order #" + o.orderId + ": " + amount + " x "
                        + p.name + " from " + p.supplierName);
                created++;
            }
        }
        if (created == 0) {
            System.out.println("No new orders needed.");
        } else {
            store.save();
            System.out.println(created + " order(s) created. They need owner approval.");
        }
    }

    private void createOneOrder() {
        String id = input.readLine("Product ID: ").toUpperCase();
        Product p = store.findProduct(id);
        if (p == null) {
            System.out.println("No product with that ID.");
            return;
        }
        if (store.hasOpenOrder(p.id)
                && !input.readYesNo("This product already has an open order. Create another?")) {
            System.out.println("Cancelled.");
            return;
        }
        int amount = input.readPositiveInt("Quantity to order: ");
        PurchaseOrder o = newOrder(p.id, amount);
        if (o != null) {
            store.save();
            System.out.println("Order #" + o.orderId + " created and waiting for owner approval.");
        }
    }

    
    private PurchaseOrder newOrder(String productId, int amount) {
        PurchaseOrder o = new PurchaseOrder(store.nextOrderId(), productId, amount,
                auth.currentUser.username);
        if (!store.addOrder(o)) {
            System.out.println("The order list is full.");
            return null;
        }
        return o;
    }

    

    
    public static void display(PurchaseOrder[] s) {
        int shown = 0;
        System.out.println(PurchaseOrder.tableHeader());
        for (int i = 0; i < s.length; i++) {
            if (s[i] != null) {
                System.out.println(s[i]);
                shown++;
            }
        }
        if (shown == 0)
            System.out.println("No orders yet.");
    }

    
    private int displayWithStatus(String status) {
        int count = 0;
        for (int i = 0; i < store.orderCount; i++) {
            if (store.orders[i].status.equals(status)) {
                if (count == 0)
                    System.out.println(PurchaseOrder.tableHeader());
                System.out.println(store.orders[i]);
                count++;
            }
        }
        return count;
    }

    private PurchaseOrder findOrder(int orderId, String status) {
        for (int i = 0; i < store.orderCount; i++) {
            PurchaseOrder o = store.orders[i];
            if (o.orderId == orderId && o.status.equals(status))
                return o;
        }
        return null;
    }

    

    private void approveOrReject() {
        if (!auth.isOwner()) {
            System.out.println("Access denied: only the owner can approve orders.");
            return;
        }
        if (displayWithStatus("PENDING") == 0) {
            System.out.println("No pending orders.");
            return;
        }
        int orderId = input.readInt("Order number: ");
        PurchaseOrder o = findOrder(orderId, "PENDING");
        if (o == null) {
            System.out.println("No pending order with that number.");
            return;
        }

        int choice = input.readIntInRange("1 = Approve, 2 = Reject, 0 = Cancel: ", 0, 2);
        switch (choice) {
            case 1:
                o.status = "APPROVED";
                System.out.println("Order #" + orderId + " approved. Send it to the supplier.");
                break;
            case 2:
                o.status = "REJECTED";
                System.out.println("Order #" + orderId + " rejected.");
                break;
            default:
                System.out.println("Cancelled.");
                return;
        }
        store.save();
    }

    

    private void recordDelivery() {
        if (displayWithStatus("APPROVED") == 0) {
            System.out.println("No approved orders waiting for delivery.");
            return;
        }
        int orderId = input.readInt("Order number that arrived: ");
        PurchaseOrder o = findOrder(orderId, "APPROVED");
        if (o == null) {
            System.out.println("No approved order with that number.");
            return;
        }
        Product p = store.findProduct(o.productId);
        if (p == null) {
            System.out.println("That product no longer exists in the inventory.");
            return;
        }
        int received = input.readPositiveInt("Quantity received (ordered " + o.quantity + "): ");
        p.addStock(received);
        o.status = "DELIVERED";
        store.save();
        System.out.println("Stock updated. " + p.name + " now has " + p.quantity + " in stock.");
    }
}
