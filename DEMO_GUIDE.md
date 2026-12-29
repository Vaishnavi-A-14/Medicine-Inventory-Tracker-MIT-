# Live Demo Guide — Medicine Inventory Tracker (MIT)

Use this guide during the **1BCS302** hackathon evaluation to execute and explain every required feature smoothly in **6–8 minutes**.

## Pre-Demo Check
Compile and run from the project root:
```powershell
javac -d out src\Main.java src\model\*.java src\service\*.java src\exception\*.java
java -cp out Main
```
You will immediately see the constructor messages as the 6 sample medicines are loaded, followed by the main menu.

---

## Step-by-Step Demo Script with Sample Inputs

| Step | What to Show | Menu Option & Exact Inputs | Expected Output / Talking Point |
| :--- | :--- | :--- | :--- |
| 1 | **Non-numeric input handling** (Module 1) | Choice: `abc` | Prints `Invalid input! Please enter a numeric menu choice.` and loops back cleanly without crashing. |
| 2 | **View all preloaded medicines** (Module 2 & Features) | Choice: `3` | Aligned table showing all 6 medicines (`OK`, `LOW STOCK`, `EXPIRED`, `EXPIRED/LOW`). |
| 3 | **Invalid stock: negative value** (Module 4) | Choice: `1` → ID: `107` → Name: `Zinc Tablet` → Category: `1` → Quantity: `-10` | Throws `InvalidStockException`, caught in `catch`, prints `[Finally] Add medicine validation block completed.` |
| 4 | **Invalid stock: overstocking** (Module 4) | Choice: `1` → ID: `107` → Name: `Zinc Tablet` → Category: `1` → Quantity: `25000` | Rejects quantity above `10000` via `InvalidStockException`; `finally` block runs visibly. |
| 5 | **Duplicate ID rejection** (Module 2) | Choice: `1` → ID: `101` | Immediately rejects duplicate ID `101` (`Paracetamol 500mg`). |
| 6 | **Add valid medicine + invalid date check** (Modules 2, 4, 5) | Choice: `1` → ID: `107` → Name: `Cetirizine 10mg` → Category: `1` → Quantity: `60` → Date: `2026-02-30` (rejected!) → Date: `2027-08-15` | Strict `LocalDate` parser rejects impossible date `2026-02-30`, accepts `2027-08-15`. Parameterized constructors `Item(int, String)` and `Medicine(...)` print their messages. Quantity `60` is autoboxed into `Integer`. |
| 7 | **View medicine by ID** (Features) | Choice: `2` → ID: `107` | Displays full details of the newly added medicine (`Cetirizine 10mg`). |
| 8 | **Update stock (valid & invalid)** (Modules 2, 4) | First test Choice: `4` → ID: `102` → Quantity: `-5` (rejected + `finally`). Then Choice: `4` → ID: `102` → Quantity: `50` | `Amoxicillin 250mg` updates from `10` to `50` and is no longer low stock. |
| 9 | **Low stock & expired tracking** (Features) | Choice: `5`, then Choice: `6` | Option `5` lists medicines with qty `< 20` (`104`, `106`). Option `6` lists expired medicines (`103`, `106`). |
| 10 | **Stock summary by category** (Module 5 enum) | Choice: `7` | Aligned table summing medicine count and total units for `TABLET`, `SYRUP`, and `INJECTION`. |
| 11 | **Reports** (Features) | Choice: `8`, Choice: `9`, Choice: `10` | Shows Complete Inventory Report (via `generateReport()`), Reorder Report (with suggested order qty), and Expired Medicines Report. |
| 12 | **Demo: Polymorphism & Constructors** (Modules 2 & 3) | Choice: `11` | Prints: (1) default constructor `Medicine()` + setters (`901`), (2) `Item item = new Medicine(...)` calling overridden `displayDetails()` (`902`), (3) `InventoryOperations io = new InventoryManager(); io.generateReport();` displaying the **same** live inventory (including newly added ID `107` and updated ID `102`!). |
| 13 | **Demo: Multithreading** (Module 5) | Choice: `12` | Runs `stockAnalysisThread` and `inventoryReportThread`, prints thread names, synchronizes blocks so output never mixes, and waits with `join()`. |
| 14 | **Exit loop** (Module 1) | Choice: `0` | Prints goodbye message and terminates cleanly. |

---

## Likely Viva Questions & Answers

1. **Why did you use `switch` and a `do-while` loop in the menu?**
   - `do-while` ensures the menu displays at least once and repeats until the user enters `0` (Exit). `switch` cleanly maps each integer choice to a single method inside `handleMenuChoice(int choice)`.

2. **How does your program avoid crashing on non-numeric input?**
   - We read every input as a `String` using `scanner.nextLine()` and convert it using `Integer.parseInt()` inside a `try-catch (NumberFormatException e)` block. That also avoids the newline-skipping bug of `Scanner.nextInt()`.

3. **What is the difference between your default and parameterized constructors?**
   - The default constructor (`Medicine()`) takes no arguments and assigns safe placeholder values (then we populate fields using setters in Option `11`). The parameterized constructor (`Medicine(id, name, category, quantity, expiryDate)`) initializes all fields immediately in one line when adding a medicine. Both chain to `Item`'s constructor using `super(...)`.

4. **How did you achieve runtime polymorphism?**
   - Two ways in Option `11`:
     1. Parent reference to child object: `Item item = new Medicine(...); item.displayDetails();` — Java decides at runtime to invoke `Medicine`'s overridden `displayDetails()`.
     2. Interface reference to implementing class: `InventoryOperations io = new InventoryManager(); io.generateReport();`.

5. **Why does `InventoryOperations io = new InventoryManager();` see the same data as the menu?**
   - Because `inventory` inside `InventoryManager` is declared `static`, so all `InventoryManager` instances share one in-memory `Inventory` object. A `static boolean sampleDataLoaded` flag ensures sample data is loaded only once.

6. **Why did you extend `Exception` instead of `RuntimeException` for `InvalidStockException`?**
   - Extending `Exception` makes it a **checked exception**, so Java forces `validateStock()` to declare `throws InvalidStockException` and callers (`addMedicine()`, `updateStock()`) to handle it explicitly with `try-catch-finally`.

7. **When does the `finally` block execute?**
   - It always runs after `try` (and `catch`, if an exception occurred) — even when a `return` statement executes inside `try` (such as on a duplicate ID or missing medicine).

8. **Why store `quantity` as `Integer` instead of `int`?**
   - `Integer` is the wrapper class for `int`, required by Module 5 and Java collections. Assigning `int` to `Integer` triggers **autoboxing** (e.g., `this.quantity = quantity;` in `Medicine`), and reading `Integer` into `int` triggers **unboxing** (e.g., `int currentQty = this.quantity;` in `isLowStock()`).

9. **Why use `enum MedicineCategory` instead of `String`?**
   - An `enum` restricts values to only `TABLET`, `SYRUP`, and `INJECTION`, preventing typos like `"tablet"` or `"Pill"`.

10. **What is the difference between `start()` and `run()` on a Thread?**
    - Calling `start()` creates a new OS/JVM thread and runs `run()` concurrently. Calling `run()` directly would execute it synchronously on the main thread with no multithreading.

11. **Why do you call `join()` and use `synchronized (inventory)`?**
    - `join()` makes the main thread wait until both `stockAnalysisThread` and `inventoryReportThread` finish before printing the completion message and showing the menu again. `synchronized (inventory)` ensures only one thread prints its entire report/analysis block at a time so console output never interleaves.

12. **How do you reject impossible dates like `2026-02-30`?**
    - We use `DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT)`, which throws `DateTimeParseException` for non-existent calendar dates instead of silently adjusting them to `2026-02-28`.

---

## Equal Split of Modules Among `[NUMBER]` Team Members

Replace `[NUMBER]` with your actual team size and pick the matching row below:

| Team Size (`[NUMBER]`) | Member Split |
| :--- | :--- |
| **5 Members** (1 module each) | **M1:** Module 1 (`Main`, menu loop, `showMenu`, `handleMenuChoice`, non-numeric input) · **M2:** Module 2 (`Medicine`, `Inventory`, `addMedicine`, `updateStock`, `displayMedicines`, date/ID checks) · **M3:** Module 3 (`Item`, `InventoryOperations`, polymorphism demo, shared `static` inventory) · **M4:** Module 4 (`InvalidStockException`, `validateStock`, `try-catch-finally`) · **M5:** Module 5 (`MedicineCategory`, `Integer` autoboxing/unboxing, `stockAnalysisThread`, `inventoryReportThread`, `join`, `synchronized`) |
| **4 Members** | **M1:** Module 1 + View by ID / View All (`Main`, menu flow) · **M2:** Module 2 + Reports (`Inventory`, `Medicine`, low stock / expired / reorder reports) · **M3:** Module 3 + Module 4 (`Item`, `InventoryOperations`, polymorphism demo, `InvalidStockException`, `try-catch-finally`) · **M4:** Module 5 + Category Summary (`MedicineCategory`, wrappers, threads demo) |
| **3 Members** | **M1:** Modules 1 & 2 (`Main`, menu flow, `Medicine`, `Inventory`, CRUD & date checks) · **M2:** Modules 3 & 4 (`Item`, `InventoryOperations`, polymorphism demo, `InvalidStockException`, `try-catch-finally`) · **M3:** Module 5 & Reports (`MedicineCategory`, wrappers, threads demo, category summary, reports) |
| **2 Members** | **M1:** Modules 1, 2 & 3 (menu, `Item`, `Medicine`, `Inventory`, `InventoryOperations`, polymorphism demo) · **M2:** Modules 4 & 5 + Reports (`InvalidStockException`, `validateStock`, `MedicineCategory`, wrappers, threads demo, reports) |
