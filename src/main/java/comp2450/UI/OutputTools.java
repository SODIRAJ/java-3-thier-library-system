package comp2450.UI;



/**
 * Utility class for printing colored console output.
 * Provides methods to print messages in red or green using ANSI escape codes.
 */
public class OutputTools {

    /**
     * Prints the given message in red text to the console.
     *
     * @param message the text message to be printed in red
     */
    public static void red(String message) {
        System.out.printf("\u001B[31m%s\n\u001B[0m", message);
    }

    /**
     * Prints the given message in green text to the console.
     *
     * @param message the text message to be printed in green
     */
    public static void green(String message) {
        System.out.printf("\u001B[32m%s\n\u001B[0m", message);
    }
}