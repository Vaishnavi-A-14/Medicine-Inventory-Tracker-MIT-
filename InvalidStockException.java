package exception;

/**
 * Custom checked exception thrown when an invalid stock quantity is entered
 * (for example, negative stock or stock above the maximum allowed limit).
 */
public class InvalidStockException extends Exception {
    public InvalidStockException(String message) {
        super(message);
    }
}
