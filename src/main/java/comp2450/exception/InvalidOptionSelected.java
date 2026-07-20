package comp2450.exception;

/**
 * Custom exception thrown when a user selects an invalid option from a menu or input prompt.
 */
public class InvalidOptionSelected extends Exception {

    /**
     * Constructs an InvalidOptionSelected exception with a specific error message.
     *
     * @param message the detail message explaining the invalid selection
     */
    public InvalidOptionSelected(String message) {
        super(message);
    }
}
