
public class Product {


    String id;
    String name;
    String description;
    double price;
    int quantity;
    int minLevel;
    String supplierName;
    String supplierPhone;


    public Product(String id, String name, String description, double price,
                   int quantity, int minLevel, String supplierName, String supplierPhone) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.quantity = quantity;
        this.minLevel = minLevel;
        this.supplierName = supplierName;
        this.supplierPhone = supplierPhone;
    }

    public boolean isOutOfStock() {
        return quantity == 0;
    }

    public boolean isLowStock() {
        return quantity <= minLevel;
    }

    public double stockValue() {
        return price * quantity;
    }

    public void addStock(int amount) {
        quantity += amount;
    }

    public String status() {
        if (isOutOfStock())
            return "OUT OF STOCK";
        else if (isLowStock())
            return "LOW";
        else
            return "OK";
    }

    public String toString() {
        return pad(id, 10) + pad(name, 24) + pad(price + "", 10)
                + pad(quantity + "", 8) + pad(minLevel + "", 8) + status();
    }

    public static String tableHeader() {
        return pad("ID", 10) + pad("Name", 24) + pad("Price", 10)
                + pad("Qty", 8) + pad("Min", 8) + "Status";
    }

    public void displayInfo() {
        System.out.println("ID:          " + id);
        System.out.println("Name:        " + name);
        System.out.println("Description: " + description);
        System.out.println("Price:       " + price + " EGP");
        System.out.println("Quantity:    " + quantity);
        System.out.println("Min level:   " + minLevel);
        System.out.println("Supplier:    " + supplierName + " (" + supplierPhone + ")");
        System.out.println("Status:      " + status());
    }

    public static String pad(String text, int width) {
        if (text.length() >= width)
            return text.substring(0, width - 1) + " ";
        String result = text;
        for (int i = text.length(); i < width; i++)
            result += " ";
        return result;
    }
}
