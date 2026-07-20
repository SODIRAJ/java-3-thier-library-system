package comp2450.exception;

/**
 * Custom exception thrown when an input type is invalid or unsupported.
 */
public class InvalidInputTypeException extends Exception {

    /**
     * Constructs an InvalidInputTypeException with a specific error message.
     *
     * @param message the detail message explaining the cause of the exception
     */
    public InvalidInputTypeException(String message) {
        super(message);
    }

    public InvalidInputTypeException() {

    }
}
