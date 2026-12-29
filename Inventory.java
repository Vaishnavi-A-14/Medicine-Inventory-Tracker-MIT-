package service;

import model.Medicine;
import java.util.ArrayList;

/**
 * Handles in-memory storage and lookup of Medicine objects.
 */
public class Inventory {
    private ArrayList<Medicine> medicines;

    public Inventory() {
        this.medicines = new ArrayList<Medicine>();
    }

    /**
     * Adds a medicine if its ID does not already exist in the inventory.
     * Returns true if added, false if duplicate ID is found.
     */
    public boolean addMedicine(Medicine medicine) {
        if (findById(medicine.getId()) != null) {
            return false;
        }
        medicines.add(medicine);
        return true;
    }

    /**
     * Searches for a medicine by its unique ID.
     */
    public Medicine findById(int id) {
        for (int i = 0; i < medicines.size(); i++) {
            Medicine med = medicines.get(i);
            if (med.getId() == id) {
                return med;
            }
        }
        return null;
    }

    /**
     * Returns the list of all medicines stored in memory.
     */
    public ArrayList<Medicine> getAllMedicines() {
        return medicines;
    }

    /**
     * Updates the stock quantity of an existing medicine by ID.
     */
    public boolean updateStock(int id, int newQuantity) {
        Medicine med = findById(id);
        if (med == null) {
            return false;
        }
        med.setQuantity(newQuantity);
        return true;
    }

    /**
     * Returns all medicines whose quantity is below the reorder level.
     */
    public ArrayList<Medicine> getLowStockMedicines(int reorderLevel) {
        ArrayList<Medicine> lowStockList = new ArrayList<Medicine>();
        for (int i = 0; i < medicines.size(); i++) {
            Medicine med = medicines.get(i);
            if (med.isLowStock(reorderLevel)) {
                lowStockList.add(med);
            }
        }
        return lowStockList;
    }

    /**
     * Returns all medicines whose expiry date is before today.
     */
    public ArrayList<Medicine> getExpiredMedicines() {
        ArrayList<Medicine> expiredList = new ArrayList<Medicine>();
        for (int i = 0; i < medicines.size(); i++) {
            Medicine med = medicines.get(i);
            if (med.isExpired()) {
                expiredList.add(med);
            }
        }
        return expiredList;
    }
}
