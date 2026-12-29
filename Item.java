package model;

/**
 * Base class representing a general inventory item.
 * Medicine inherits id, name, and displayDetails() from this class.
 */
public class Item {
    // Protected so subclass Medicine can access these directly
    protected int id;
    protected String name;

    // Default constructor
    public Item() {
        this.id = 0;
        this.name = "Unnamed Item";
        System.out.println("[Constructor] Item() default constructor called.");
    }

    // Parameterized constructor
    public Item(int id, String name) {
        this.id = id;
        this.name = name;
        System.out.println("[Constructor] Item(int, String) parameterized constructor called.");
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    /**
     * Displays basic item details. Overridden by Medicine for polymorphism.
     */
    public void displayDetails() {
        System.out.println("Item ID   : " + id);
        System.out.println("Item Name : " + name);
    }
}
