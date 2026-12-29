# Medicine Inventory Tracker (MIT)

A beginner-friendly **Core Java (JDK 17)** console application built for the 3rd semester Java OOP hackathon (**1BCS302**). It manages medicine stock in memory using clean object-oriented programming concepts with no external libraries, GUI, database, Maven, or Gradle.

## Constraints Followed
- Core Java (JDK 17) only, console-based, in-memory storage (`ArrayList`)
- Beginner-level code: no streams, lambdas, records, or advanced design patterns
- No unused classes, fields, or methods
- Clean indentation, meaningful names, comments, and aligned table output

## Project Structure

```text
java hack/
├── src/
│   ├── Main.java
│   ├── model/
│   │   ├── Item.java
│   │   ├── Medicine.java
│   │   └── MedicineCategory.java
│   ├── service/
│   │   ├── Inventory.java
│   │   ├── InventoryManager.java
│   │   └── InventoryOperations.java
│   └── exception/
│       └── InvalidStockException.java
├── README.md
└── DEMO_GUIDE.md
```

## How to Compile and Run

Open a terminal in the project root folder (`java hack/`) and run:

### Windows PowerShell / Command Prompt
```powershell
javac -d out src\Main.java src\model\*.java src\service\*.java src\exception\*.java
java -cp out Main
```

> **Note:** If `javac` is not recognized in your terminal, ensure JDK 17 is installed and added to `PATH`, or replace `javac` and `java` with the full path to your JDK `bin` folder (for example, `"C:\Program Files\Android\Android Studio\jbr\bin\javac.exe"`).

### Preloaded Sample Data
On startup, 6 sample medicines are loaded automatically (relative to today's date so expired and valid items always work):

| ID | Name | Category | Qty | Status |
| :--- | :--- | :--- | :--- | :--- |
| 101 | Paracetamol 500mg | `TABLET` | 120 | `OK` |
| 102 | Amoxicillin 250mg | `TABLET` | 10 | `LOW STOCK` |
| 103 | Cough Syrup 100ml | `SYRUP` | 45 | `EXPIRED` |
| 104 | Vitamin D Drops | `SYRUP` | 8 | `LOW STOCK` |
| 105 | Insulin Vial 10ml | `INJECTION` | 35 | `OK` |
| 106 | Tetanus Vaccine | `INJECTION` | 5 | `EXPIRED/LOW` |

- **Reorder level threshold:** `20` units (strictly below `20` is low stock)
- **Maximum stock limit:** `10000` units (prevents overstocking)

## Class Descriptions

| Class / File | Package | Responsibility |
| :--- | :--- | :--- |
| `Main.java` | default | Application entry point. Creates `InventoryManager` and starts the menu loop. |
| `MedicineCategory.java` | `model` | Enum defining allowed categories: `TABLET`, `SYRUP`, `INJECTION`. |
| `Item.java` | `model` | Parent class storing `id` and `name`, both constructors, getters/setters, and `displayDetails()`. |
| `Medicine.java` | `model` | Child class extending `Item`. Adds `category`, `quantity` (`Integer` wrapper with autoboxing/unboxing comments), `expiryDate` (`LocalDate`), status helpers, and overridden `displayDetails()`. |
| `InvalidStockException.java` | `exception` | Custom checked exception thrown for negative stock or stock above `10000`. |
| `InventoryOperations.java` | `service` | Interface declaring `addItem()` and `generateReport()`. |
| `Inventory.java` | `service` | Stores medicines in an `ArrayList<Medicine>` and provides duplicate-safe add, search by ID, stock update, low-stock filtering, and expired filtering. |
| `InventoryManager.java` | `service` | Implements `InventoryOperations`. Coordinates the menu, input validation, `validateStock()`, reports, polymorphism demo, and multithreading demo (`stockAnalysisThread`, `inventoryReportThread`). Uses a shared `static Inventory` so all instances see the same data. |

## Requirement-to-File Mapping

| Module | Requirement | File & Member | Menu Option |
| :--- | :--- | :--- | :--- |
| **Module 1** | `showMenu()` and `handleMenuChoice(int choice)` with `switch` | `src/service/InventoryManager.java` (`showMenu`, `handleMenuChoice`) | All menu choices |
| **Module 1** | Menu loops until Exit | `src/service/InventoryManager.java` (`start` `do-while` loop) | `0` to Exit |
| **Module 1** | Handle non-numeric input without crashing | `src/service/InventoryManager.java` (`readMenuChoice`, `readInt`) | Any numeric prompt |
| **Module 2** | `Medicine`, `Inventory`, `InventoryManager` separation | `src/model/Medicine.java`, `src/service/Inventory.java`, `src/service/InventoryManager.java` | All |
| **Module 2** | Default & parameterized constructors printing messages | `src/model/Item.java`, `src/model/Medicine.java` (both called from menu) | `1` (parameterized), `11` (default + parameterized) |
| **Module 2** | `addMedicine()`, `updateStock()`, `displayMedicines()` | `src/service/InventoryManager.java` | `1`, `4`, `3` |
| **Module 2** | Store ID, name, category, quantity, expiry date (`LocalDate`); reject duplicate IDs and invalid dates | `src/model/Medicine.java`, `src/service/Inventory.java` (`addMedicine`), `src/service/InventoryManager.java` (`readValidDate`) | `1` |
| **Module 3** | `class Item { id; name; }` and `class Medicine extends Item` | `src/model/Item.java`, `src/model/Medicine.java` | `2`, `11` |
| **Module 3** | `interface InventoryOperations { addItem(); generateReport(); }` implemented by `InventoryManager` | `src/service/InventoryOperations.java`, `src/service/InventoryManager.java` | `1`, `8`, `11` |
| **Module 3** | `InventoryOperations io = new InventoryManager(); io.generateReport();` seeing same data | `src/service/InventoryManager.java` (`static inventory`, `runPolymorphismDemo`) | `11` |
| **Module 3** | `Item item = new Medicine(...); item.displayDetails();` | `src/service/InventoryManager.java` (`runPolymorphismDemo`), `src/model/Medicine.java` | `11` |
| **Module 4** | Custom checked exception `InvalidStockException` | `src/exception/InvalidStockException.java` | `1`, `4` |
| **Module 4** | `validateStock(int quantity) throws InvalidStockException` (negative & overstock) | `src/service/InventoryManager.java` (`validateStock`) | `1`, `4` |
| **Module 4** | `try-catch-finally` with visible `finally` message | `src/service/InventoryManager.java` (`addMedicine`, `updateStock`) | `1`, `4` |
| **Module 5** | Threads named `stockAnalysisThread` and `inventoryReportThread` overriding `run()`, using `start()`, `join()`, thread name, and `synchronized` | `src/service/InventoryManager.java` (`StockAnalysisThread`, `InventoryReportThread`, `runThreadsDemo`) | `12` |
| **Module 5** | `enum MedicineCategory { TABLET, SYRUP, INJECTION }` | `src/model/MedicineCategory.java` | `1`, `3`, `7`, `11` |
| **Module 5** | Quantity stored as `Integer` with autoboxing & unboxing comments | `src/model/Medicine.java`, `src/service/InventoryManager.java` | `1`–`12` |
| **Features** | View by ID, view all, low stock, expired, category summary | `src/service/InventoryManager.java` | `2`, `3`, `5`, `6`, `7` |
| **Features** | Complete inventory report, reorder report, expired report | `src/service/InventoryManager.java` | `8`, `9`, `10` |
| **Features** | Polymorphism demo & Multithreading demo | `src/service/InventoryManager.java` | `11`, `12` |
| **Features** | Preloaded sample data (includes low-stock & expired items) | `src/service/InventoryManager.java` (`preloadSampleData`) | Startup |
