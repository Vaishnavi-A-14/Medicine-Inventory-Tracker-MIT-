package service;

import exception.InvalidStockException;
import model.Item;
import model.Medicine;
import model.MedicineCategory;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Coordinates the console menu, user input, validation, reports,
 * polymorphism demo, and multithreading demo.
 *
 * Uses a static Inventory so that:
 * InventoryOperations io = new InventoryManager();
 * io.generateReport();
 * always accesses the exact same in-memory data as the menu.
 */
public class InventoryManager implements InventoryOperations {
    public static final int REORDER_LEVEL = 20;
    public static final int MAX_STOCK = 10000;

    // STRICT resolver rejects impossible calendar dates like 2026-02-30
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("uuuu-MM-dd")
            .withResolverStyle(ResolverStyle.STRICT);

    // Shared in-memory inventory and input scanner across all InventoryManager
    // instances
    private static Inventory inventory = new Inventory();
    private static boolean sampleDataLoaded = false;
    private static Scanner scanner = new Scanner(System.in);

    /**
     * Loads sample data once so every InventoryManager instance shares it without
     * duplicating entries.
     */
    public InventoryManager() {
        if (!sampleDataLoaded) {
            preloadSampleData();
            sampleDataLoaded = true;
        }
    }

    private void preloadSampleData() {
        System.out.println("\nLoading sample medicine data...");
        LocalDate today = LocalDate.now();
        inventory.addMedicine(
                new Medicine(101, "Paracetamol 500mg", MedicineCategory.TABLET, 120, today.plusMonths(10)));
        inventory.addMedicine(new Medicine(102, "Amoxicillin 250mg", MedicineCategory.TABLET, 10, today.plusMonths(6)));
        inventory.addMedicine(new Medicine(103, "Cough Syrup 100ml", MedicineCategory.SYRUP, 45, today.minusDays(15)));
        inventory.addMedicine(new Medicine(104, "Vitamin D Drops", MedicineCategory.SYRUP, 8, today.plusMonths(8)));
        inventory.addMedicine(
                new Medicine(105, "Insulin Vial 10ml", MedicineCategory.INJECTION, 35, today.plusMonths(4)));
        inventory.addMedicine(new Medicine(106, "Tetanus Vaccine", MedicineCategory.INJECTION, 5, today.minusDays(40)));
        System.out.println("Sample data loaded successfully (" + inventory.getAllMedicines().size() + " medicines).\n");
    }

    // ==================== MODULE 1: CONTROL FLOW & MENU ====================

    /**
     * Runs the main menu loop until the user chooses Exit (0).
     */
    public void start() {
        int choice = -1;
        do {
            showMenu();
            choice = readMenuChoice();
            handleMenuChoice(choice);
        } while (choice != 0);
    }

    public void showMenu() {
        System.out.println("\n============================================================");
        System.out.println("      MEDICINE INVENTORY TRACKER (MIT) - MAIN MENU");
        System.out.println("============================================================");
        System.out.println("  1. Add Medicine");
        System.out.println("  2. View Medicine by ID");
        System.out.println("  3. View All Medicines");
        System.out.println("  4. Update Medicine Stock");
        System.out.println("  5. View Low Stock Medicines (Below " + REORDER_LEVEL + " units)");
        System.out.println("  6. View Expired Medicines");
        System.out.println("  7. Stock Summary by Category");
        System.out.println("  8. Complete Inventory Report");
        System.out.println("  9. Reorder Report");
        System.out.println(" 10. Expired Medicines Report");
        System.out.println(" 11. Demo: Polymorphism & Constructors");
        System.out.println(" 12. Demo: Multithreading (Analysis & Report)");
        System.out.println("  0. Exit");
        System.out.println("============================================================");
    }

    private int readMenuChoice() {
        System.out.print("Enter your choice: ");
        String input = scanner.nextLine().trim();
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid input! Please enter a numeric menu choice.");
            return -1;
        }
    }

    public void handleMenuChoice(int choice) {
        switch (choice) {
            case 1:
                addItem();
                break;
            case 2:
                viewMedicineById();
                break;
            case 3:
                displayMedicines();
                break;
            case 4:
                updateStock();
                break;
            case 5:
                displayLowStockMedicines();
                break;
            case 6:
                displayExpiredMedicines();
                break;
            case 7:
                displayCategorySummary();
                break;
            case 8:
                generateReport();
                break;
            case 9:
                displayReorderReport();
                break;
            case 10:
                displayExpiredReport();
                break;
            case 11:
                runPolymorphismDemo();
                break;
            case 12:
                runThreadsDemo();
                break;
            case 0:
                System.out.println("Thank you for using Medicine Inventory Tracker. Exiting...");
                break;
            case -1:
                // Non-numeric input message already printed in readMenuChoice()
                break;
            default:
                System.out.println("Invalid choice! Please select an option from 0 to 12.");
                break;
        }
    }

    // ==================== MODULE 3: INTERFACE METHODS ====================

    @Override
    public void addItem() {
        addMedicine();
    }

    @Override
    public void generateReport() {
        printCompleteInventoryReport();
    }

    // ==================== MODULE 4: EXCEPTION VALIDATION ====================

    /**
     * Validates that stock quantity is not negative and does not exceed MAX_STOCK.
     */
    public void validateStock(int quantity) throws InvalidStockException {
        if (quantity < 0) {
            throw new InvalidStockException(
                    "Stock quantity cannot be negative. You entered: " + quantity);
        }
        if (quantity > MAX_STOCK) {
            throw new InvalidStockException(
                    "Stock quantity (" + quantity + ") exceeds maximum limit of "
                            + MAX_STOCK + " to prevent overstocking.");
        }
    }

    // ==================== MODULE 2: CORE OPERATIONS ====================

    public void addMedicine() {
        System.out.println("\n--- Add New Medicine ---");
        try {
            int id = readInt("Enter Medicine ID: ");
            if (inventory.findById(id) != null) {
                System.out.println("Error: Medicine with ID " + id + " already exists. Duplicate IDs are not allowed.");
                return;
            }

            System.out.print("Enter Medicine Name: ");
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) {
                System.out.println("Error: Medicine name cannot be empty.");
                return;
            }

            MedicineCategory category = readCategory();
            int quantity = readInt("Enter Quantity (0 to " + MAX_STOCK + "): ");
            validateStock(quantity);

            LocalDate expiryDate = readValidDate("Enter Expiry Date (YYYY-MM-DD): ");
            Medicine newMed = new Medicine(id, name, category, quantity, expiryDate);

            if (inventory.addMedicine(newMed)) {
                System.out.println("Medicine added successfully!");
            } else {
                System.out.println("Error: Could not add medicine due to duplicate ID.");
            }
        } catch (InvalidStockException e) {
            System.out.println("Stock Validation Error: " + e.getMessage());
        } finally {
            System.out.println("[Finally] Add medicine validation block completed.");
        }
    }

    public void viewMedicineById() {
        System.out.println("\n--- View Medicine by ID ---");
        int id = readInt("Enter Medicine ID to search: ");
        Medicine med = inventory.findById(id);
        if (med == null) {
            System.out.println("Medicine with ID " + id + " was not found.");
        } else {
            med.displayDetails();
        }
    }

    public void displayMedicines() {
        System.out.println("\n--- All Medicines in Inventory ---");
        printMedicineTable(inventory.getAllMedicines());
    }

    public void updateStock() {
        System.out.println("\n--- Update Medicine Stock ---");
        try {
            int id = readInt("Enter Medicine ID to update: ");
            Medicine med = inventory.findById(id);
            if (med == null) {
                System.out.println("Medicine with ID " + id + " was not found.");
                return;
            }

            int currentQty = med.getQuantity(); // Unboxing: Integer to int
            System.out.println("Current Medicine : " + med.getName());
            System.out.println("Current Quantity : " + currentQty);

            int newQuantity = readInt("Enter New Quantity (0 to " + MAX_STOCK + "): ");
            validateStock(newQuantity);

            if (inventory.updateStock(id, newQuantity)) {
                System.out.println("Stock updated successfully! New quantity: " + newQuantity);
            }
        } catch (InvalidStockException e) {
            System.out.println("Stock Validation Error: " + e.getMessage());
        } finally {
            System.out.println("[Finally] Stock update operation completed.");
        }
    }

    // ==================== TRACKING & REPORTS ====================

    private void displayLowStockMedicines() {
        System.out.println("\n--- Low Stock Medicines (Quantity < " + REORDER_LEVEL + ") ---");
        ArrayList<Medicine> lowList = inventory.getLowStockMedicines(REORDER_LEVEL);
        if (lowList.isEmpty()) {
            System.out.println("No low-stock medicines found.");
        } else {
            printMedicineTable(lowList);
        }
    }

    private void displayExpiredMedicines() {
        System.out.println("\n--- Expired Medicines (Before " + LocalDate.now() + ") ---");
        ArrayList<Medicine> expiredList = inventory.getExpiredMedicines();
        if (expiredList.isEmpty()) {
            System.out.println("No expired medicines found.");
        } else {
            printMedicineTable(expiredList);
        }
    }

    private void displayCategorySummary() {
        System.out.println("\n--- Stock Summary by Category ---");
        System.out.println("+------------+----------------+---------------+");
        System.out.printf("| %-10s | %-14s | %-13s |%n", "Category", "Medicine Count", "Total Units");
        System.out.println("+------------+----------------+---------------+");

        MedicineCategory[] categories = MedicineCategory.values();
        ArrayList<Medicine> all = inventory.getAllMedicines();

        for (int c = 0; c < categories.length; c++) {
            MedicineCategory cat = categories[c];
            int count = 0;
            int totalUnits = 0;

            for (int i = 0; i < all.size(); i++) {
                Medicine med = all.get(i);
                if (med.getCategory() == cat) {
                    count++;
                    int qty = med.getQuantity(); // Unboxing: Integer to int
                    totalUnits += qty;
                }
            }
            System.out.printf("| %-10s | %-14d | %-13d |%n", cat, count, totalUnits);
        }
        System.out.println("+------------+----------------+---------------+");
    }

    private void printCompleteInventoryReport() {
        ArrayList<Medicine> all = inventory.getAllMedicines();
        int totalUnits = 0;
        for (int i = 0; i < all.size(); i++) {
            int qty = all.get(i).getQuantity(); // Unboxing: Integer to int
            totalUnits += qty;
        }
        int lowCount = inventory.getLowStockMedicines(REORDER_LEVEL).size();
        int expiredCount = inventory.getExpiredMedicines().size();

        System.out.println("\n===============================================================================");
        System.out.println("                       COMPLETE INVENTORY REPORT");
        System.out.println("                       Date: " + LocalDate.now());
        System.out.println("===============================================================================");
        printMedicineTable(all);
        System.out.println("Total Medicine Types : " + all.size());
        System.out.println("Total Stock Units    : " + totalUnits);
        System.out.println("Low Stock Count      : " + lowCount + " (below " + REORDER_LEVEL + " units)");
        System.out.println("Expired Count        : " + expiredCount);
        System.out.println("===============================================================================");
    }

    private void displayReorderReport() {
        ArrayList<Medicine> lowList = inventory.getLowStockMedicines(REORDER_LEVEL);
        System.out.println("\n===============================================================================");
        System.out.println("                           REORDER REPORT");
        System.out.println("                 Reorder Level Threshold: " + REORDER_LEVEL + " units");
        System.out.println("===============================================================================");

        if (lowList.isEmpty()) {
            System.out.println("All medicines are sufficiently stocked. No reorders needed.");
        } else {
            System.out.println("+------+----------------------+------------+------+------------+--------------+");
            System.out.printf("| %-4s | %-20s | %-10s | %-4s | %-10s | %-12s |%n",
                    "ID", "Name", "Category", "Qty", "Order Qty", "Expiry Date");
            System.out.println("+------+----------------------+------------+------+------------+--------------+");

            for (int i = 0; i < lowList.size(); i++) {
                Medicine med = lowList.get(i);
                int currentQty = med.getQuantity(); // Unboxing: Integer to int
                int suggestedOrder = (REORDER_LEVEL * 2) - currentQty;
                System.out.printf("| %-4d | %-20s | %-10s | %-4d | %-10d | %-12s |%n",
                        med.getId(), truncate(med.getName(), 20), med.getCategory(),
                        currentQty, suggestedOrder, med.getExpiryDate());
            }
            System.out.println("+------+----------------------+------------+------+------------+--------------+");
        }
        System.out.println("===============================================================================");
    }

    private void displayExpiredReport() {
        ArrayList<Medicine> expiredList = inventory.getExpiredMedicines();
        System.out.println("\n===============================================================================");
        System.out.println("                       EXPIRED MEDICINES REPORT");
        System.out.println("                       Date: " + LocalDate.now());
        System.out.println("===============================================================================");

        if (expiredList.isEmpty()) {
            System.out.println("No expired medicines in inventory.");
        } else {
            int totalExpiredUnits = 0;
            for (int i = 0; i < expiredList.size(); i++) {
                int qty = expiredList.get(i).getQuantity(); // Unboxing: Integer to int
                totalExpiredUnits += qty;
            }
            printMedicineTable(expiredList);
            System.out.println("Action Required : Remove " + expiredList.size()
                    + " expired medicine type(s) (" + totalExpiredUnits + " total units).");
        }
        System.out.println("===============================================================================");
    }

    // ==================== MODULE 3 DEMO: POLYMORPHISM & CONSTRUCTORS
    // ====================

    private void runPolymorphismDemo() {
        System.out.println("\n============================================================");
        System.out.println("        DEMO: CONSTRUCTORS & RUNTIME POLYMORPHISM");
        System.out.println("============================================================");

        // 1. Default constructor + setters (temporary object, not added to live
        // inventory)
        System.out.println("\n[1] Default Constructor Demo (Medicine):");
        Medicine defaultMed = new Medicine();
        defaultMed.setId(901);
        defaultMed.setName("Demo ORS Packet");
        defaultMed.setCategory(MedicineCategory.TABLET);
        defaultMed.setQuantity(50);
        defaultMed.setExpiryDate(LocalDate.now().plusMonths(12));
        defaultMed.displayDetails();

        // 2. Parent reference holding child object -> calls overridden displayDetails()
        System.out.println("\n[2] Parent Reference Demo (Item item = new Medicine(...)):");
        Item item = new Medicine(902, "Demo Saline Drip", MedicineCategory.INJECTION, 25,
                LocalDate.now().plusMonths(9));
        item.displayDetails();

        // 3. Interface reference accessing shared inventory data
        System.out.println("\n[3] Interface Reference Demo (InventoryOperations io = new InventoryManager()):");
        InventoryOperations io = new InventoryManager();
        io.generateReport();
        System.out.println("(Note: Temporary demo items 901 and 902 were NOT added to the main inventory.)");
    }

    // ==================== MODULE 5 DEMO: MULTITHREADING ====================

    /**
     * Thread that analyzes low-stock and expired medicines.
     */
    private class StockAnalysisThread extends Thread {
        @Override
        public void run() {
            synchronized (inventory) {
                System.out.println("\n[" + Thread.currentThread().getName() + "] STARTED - Analyzing stock health...");
                try {
                    Thread.sleep(150);
                } catch (InterruptedException e) {
                    System.out.println("[" + Thread.currentThread().getName() + "] Interrupted.");
                }

                ArrayList<Medicine> lowList = inventory.getLowStockMedicines(REORDER_LEVEL);
                ArrayList<Medicine> expiredList = inventory.getExpiredMedicines();

                System.out.println("[" + Thread.currentThread().getName() + "] Low Stock Medicines (< "
                        + REORDER_LEVEL + "): " + lowList.size());
                for (int i = 0; i < lowList.size(); i++) {
                    Medicine med = lowList.get(i);
                    int qty = med.getQuantity(); // Unboxing: Integer to int
                    System.out.println("   -> ID " + med.getId() + ": " + med.getName() + " (Qty: " + qty + ")");
                }

                System.out.println("[" + Thread.currentThread().getName() + "] Expired Medicines: "
                        + expiredList.size());
                for (int i = 0; i < expiredList.size(); i++) {
                    Medicine med = expiredList.get(i);
                    System.out.println("   -> ID " + med.getId() + ": " + med.getName()
                            + " (Expired: " + med.getExpiryDate() + ")");
                }
                System.out.println("[" + Thread.currentThread().getName() + "] FINISHED.");
            }
        }
    }

    /**
     * Thread that displays inventory reports.
     */
    private class InventoryReportThread extends Thread {
        @Override
        public void run() {
            synchronized (inventory) {
                System.out.println("\n[" + Thread.currentThread().getName() + "] STARTED - Generating report...");
                try {
                    Thread.sleep(150);
                } catch (InterruptedException e) {
                    System.out.println("[" + Thread.currentThread().getName() + "] Interrupted.");
                }

                printCompleteInventoryReport();
                System.out.println("[" + Thread.currentThread().getName() + "] FINISHED.");
            }
        }
    }

    private void runThreadsDemo() {
        System.out.println("\n============================================================");
        System.out.println("                 DEMO: MULTITHREADING");
        System.out.println("============================================================");

        Thread stockAnalysisThread = new StockAnalysisThread();
        stockAnalysisThread.setName("stockAnalysisThread");

        Thread inventoryReportThread = new InventoryReportThread();
        inventoryReportThread.setName("inventoryReportThread");

        System.out.println("Starting threads: " + stockAnalysisThread.getName()
                + " and " + inventoryReportThread.getName() + "...");

        stockAnalysisThread.start();
        inventoryReportThread.start();

        try {
            stockAnalysisThread.join();
            inventoryReportThread.join();
            System.out.println("\nBoth threads finished cleanly without overlapping output.");
        } catch (InterruptedException e) {
            System.out.println("Main thread was interrupted while waiting: " + e.getMessage());
        }
    }

    // ==================== HELPER METHODS ====================

    private void printMedicineTable(ArrayList<Medicine> list) {
        if (list.isEmpty()) {
            System.out.println("Inventory is currently empty.");
            return;
        }
        System.out.println("+------+----------------------+------------+------+--------------+-------------+");
        System.out.printf("| %-4s | %-20s | %-10s | %-4s | %-12s | %-11s |%n",
                "ID", "Name", "Category", "Qty", "Expiry Date", "Status");
        System.out.println("+------+----------------------+------------+------+--------------+-------------+");
        for (int i = 0; i < list.size(); i++) {
            Medicine med = list.get(i);
            int qty = med.getQuantity(); // Unboxing: Integer to int
            System.out.printf("| %-4d | %-20s | %-10s | %-4d | %-12s | %-11s |%n",
                    med.getId(),
                    truncate(med.getName(), 20),
                    med.getCategory(),
                    qty,
                    med.getExpiryDate(),
                    med.getStatus(REORDER_LEVEL));
        }
        System.out.println("+------+----------------------+------------+------+--------------+-------------+");
    }

    private String truncate(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a valid integer.");
            }
        }
    }

    private MedicineCategory readCategory() {
        while (true) {
            System.out.println("Select Category:");
            System.out.println("  1. TABLET");
            System.out.println("  2. SYRUP");
            System.out.println("  3. INJECTION");
            int choice = readInt("Enter category choice (1-3): ");
            switch (choice) {
                case 1:
                    return MedicineCategory.TABLET;
                case 2:
                    return MedicineCategory.SYRUP;
                case 3:
                    return MedicineCategory.INJECTION;
                default:
                    System.out.println("Invalid category! Please choose 1, 2, or 3.");
            }
        }
    }

    private LocalDate readValidDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return LocalDate.parse(input, DATE_FORMAT);
            } catch (DateTimeParseException e) {
                System.out.println(
                        "Invalid date! Please use a real calendar date in YYYY-MM-DD format (e.g., 2027-06-30).");
            }
        }
    }
}
