// Task 5 (Danya): Feature 3 - Dashboard and reports.
public class Dashboard {

    DataStore store;

    public Dashboard(DataStore store) {
        this.store = store;
    }

    public void show() {
        int totalUnits = 0;
        int outOfStock = 0;
        for (int i = 0; i < store.productCount; i++) {
            totalUnits += store.products[i].quantity;
            if (store.products[i].isOutOfStock())
                outOfStock++;
        }

        System.out.println("\n=========== OneSalt Dashboard ===========");
        System.out.println("Products:                " + store.productCount);
        System.out.println("Units in stock:          " + totalUnits);
        System.out.println("Total stock value:       " + totalValue(store.products, store.productCount, 0) + " EGP");
        System.out.println("Low stock (incl. out):   " + countLowStock());
        System.out.println("Out of stock:            " + outOfStock);

        Product top = mostValuable();
        if (top != null)
            System.out.println("Most valuable stock:     " + top.name + " (" + top.stockValue() + " EGP)");
        System.out.println("=========================================");

        if (countLowStock() > 0) {
            System.out.println("\nItems that need restocking:");
            System.out.println(Product.tableHeader());
            for (int i = 0; i < store.productCount; i++) {
                if (store.products[i].isLowStock())
                    System.out.println(store.products[i]);
            }
        }

        showOrderTable();
    }

    // RECURSION: value of this product + value of all the products after it
    public static double totalValue(Product[] arr, int count, int index) {
        if (index < 0 || count > arr.length)
            return 0;                                                       // guard (Lecture 8, rule 1)
        if (index >= count)
            return 0;                                                       // base case
        return arr[index].stockValue() + totalValue(arr, count, index + 1); // recursive step
    }

    public int countLowStock() {
        int count = 0;
        for (int i = 0; i < store.productCount; i++) {
            if (store.products[i].isLowStock())
                count++;
        }
        return count;
    }

    // the product with the highest stock value (like findMax in Lecture 11)
    public Product mostValuable() {
        if (store.productCount == 0)
            return null;
        Product max = store.products[0];
        for (int i = 1; i < store.productCount; i++) {
            if (store.products[i].stockValue() > max.stockValue())
                max = store.products[i];
        }
        return max;
    }

    // ---------- 2-D array: orders per product and status (Lecture 12) ----------

    // row i = product i, column j = status j, each cell = how many orders
    public int[][] buildOrderTable(String[] statuses) {
        int[][] table = new int[store.productCount][statuses.length];   // all 0 at the start

        for (int k = 0; k < store.orderCount; k++) {
            PurchaseOrder o = store.orders[k];
            int row = store.findProductIndex(o.productId);
            for (int j = 0; j < statuses.length; j++) {
                if (row != -1 && o.status.equals(statuses[j]))
                    table[row][j]++;
            }
        }
        return table;
    }

    // one total per row (rowSums from Lecture 12)
    public static int[] rowSums(int[][] arr) {
        int[] sums = new int[arr.length];
        for (int i = 0; i < arr.length; i++)
            for (int j = 0; j < arr[i].length; j++)
                sums[i] += arr[i][j];
        return sums;
    }

    public void showOrderTable() {
        String[] statuses = {"PENDING", "APPROVED", "REJECTED", "DELIVERED"};
        int[][] table = buildOrderTable(statuses);
        int[] totals = rowSums(table);

        System.out.println("\nOrders per product:");
        String header = Product.pad("Product", 10);
        for (int j = 0; j < statuses.length; j++)
            header += Product.pad(statuses[j], 11);
        System.out.println(header + "Total");

        for (int i = 0; i < table.length; i++) {
            String line = Product.pad(store.products[i].id, 10);
            for (int j = 0; j < table[i].length; j++)
                line += Product.pad(table[i][j] + "", 11);
            System.out.println(line + totals[i]);
        }
    }
}
