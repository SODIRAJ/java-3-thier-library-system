package comp2450.exception;

/**
 * Custom exception thrown when a user input is too short to be considered valid.
 */
public class ShortInputException extends Exception {

    /**
     * Constructs a ShortInputException with a specific error message.
     *
     * @param message the detail message explaining the short input violation
     */
    public ShortInputException(String message) {
        super(message);
    }
}
