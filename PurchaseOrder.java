
public class PurchaseOrder {


    int orderId;
    String productId;
    int quantity;
    String status;
    String createdBy;

    public PurchaseOrder(int orderId, String productId, int quantity, String createdBy) {
        this.orderId = orderId;
        this.productId = productId;
        this.quantity = quantity;
        this.status = "PENDING";
        this.createdBy = createdBy;
    }


    public PurchaseOrder(int orderId, String productId, int quantity, String status, String createdBy) {
        this.orderId = orderId;
        this.productId = productId;
        this.quantity = quantity;
        this.status = status;
        this.createdBy = createdBy;
    }


    public boolean isOpen() {
        return status.equals("PENDING") || status.equals("APPROVED");
    }

    public String toString() {
        return Product.pad("#" + orderId, 8) + Product.pad(productId, 10)
                + Product.pad(quantity + "", 8) + Product.pad(status, 12) + createdBy;
    }

    public static String tableHeader() {
        return Product.pad("Order", 8) + Product.pad("Product", 10)
                + Product.pad("Qty", 8) + Product.pad("Status", 12) + "Created by";
    }
}
