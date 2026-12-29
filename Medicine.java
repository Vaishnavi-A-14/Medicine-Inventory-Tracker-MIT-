package model;

import java.time.LocalDate;

/**
 * Subclass of Item representing a medicine in the inventory.
 * Stores category (enum), quantity (Integer wrapper), and expiry date
 * (LocalDate).
 */
public class Medicine extends Item {
    private MedicineCategory category;
    private Integer quantity; // Wrapper class Integer (demonstrates autoboxing and unboxing)
    private LocalDate expiryDate;

    // Default constructor
    public Medicine() {
        super();
        this.category = MedicineCategory.TABLET;
        this.quantity = 0; // Autoboxing: primitive int 0 is converted to Integer object
        this.expiryDate = LocalDate.now().plusYears(1);
        System.out.println("[Constructor] Medicine() default constructor called.");
    }

    // Parameterized constructor
    public Medicine(int id, String name, MedicineCategory category, int quantity, LocalDate expiryDate) {
        super(id, name);
        this.category = category;
        this.quantity = quantity; // Autoboxing: primitive int parameter is converted to Integer object
        this.expiryDate = expiryDate;
        System.out.println("[Constructor] Medicine(...) parameterized constructor called for: " + name);
    }

    public MedicineCategory getCategory() {
        return category;
    }

    public void setCategory(MedicineCategory category) {
        this.category = category;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity; // Autoboxing: primitive int is boxed into Integer
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    /**
     * Checks whether this medicine has passed its expiry date.
     */
    public boolean isExpired() {
        return expiryDate.isBefore(LocalDate.now());
    }

    /**
     * Checks whether stock quantity is strictly below the given reorder level.
     */
    public boolean isLowStock(int reorderLevel) {
        int currentQty = this.quantity; // Unboxing: Integer object is converted to primitive int
        return currentQty < reorderLevel;
    }

    /**
     * Returns a short status label for table displays.
     */
    public String getStatus(int reorderLevel) {
        boolean expired = isExpired();
        boolean low = isLowStock(reorderLevel);
        if (expired && low) {
            return "EXPIRED/LOW";
        } else if (expired) {
            return "EXPIRED";
        } else if (low) {
            return "LOW STOCK";
        } else {
            return "OK";
        }
    }

    /**
     * Overrides Item.displayDetails() to show complete medicine information.
     * Demonstrates runtime polymorphism when called via an Item reference.
     */
    @Override
    public void displayDetails() {
        int qty = this.quantity; // Unboxing: Integer object is converted to primitive int
        System.out.println("----------------------------------------");
        System.out.println("Medicine ID   : " + id);
        System.out.println("Medicine Name : " + name);
        System.out.println("Category      : " + category);
        System.out.println("Quantity      : " + qty);
        System.out.println("Expiry Date   : " + expiryDate);
        System.out.println("Expired?      : " + (isExpired() ? "YES" : "NO"));
        System.out.println("----------------------------------------");
    }
}
