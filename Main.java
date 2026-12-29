import service.InventoryManager;

/**
 * Entry point for the Medicine Inventory Tracker (MIT) console application.
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("     WELCOME TO MEDICINE INVENTORY TRACKER (MIT)");
        System.out.println("============================================================");

        InventoryManager manager = new InventoryManager();
        manager.start();
    }
}
