package comp2450.logic;

import comp2450.exception.InvalidInputTypeException;
import comp2450.exception.InvalidOptionSelected;
import comp2450.exception.ShortInputException;

import static comp2450.UI.OutputTools.green;
import static comp2450.UI.OutputTools.red;

/**
 * Communicates the number of successes and failures between a test suite and
 * a test runner.
 */
public class ValidationTest {
    private int successes;
    private int failures;
    private final UserInputValidation validation;

    /**
     * Initializes the ValidationTest with a new UserInputValidation instance.
     */
    public ValidationTest() {
        validation = new UserInputValidation();
    }

    /**
     * Returns the test results containing the number of successes and failures.
     * @return TestResults object with successes and failures
     */
    public TestResults result() {
        return new TestResults(successes, failures);
    }

    /**
     * Tests validation of a single digit input.
     * @param text The input string to validate
     * @param max The maximum allowed value
     * @param message The message to display for the test result
     * @return The validated number, or -1 if invalid
     */
    public int testSingleDigit(String text, int max, String message) {
        int number = -1;
        try {
            number = validation.numbersValidation(text, max);
            pass(message);
        } catch (InvalidInputTypeException | InvalidOptionSelected e) {
            pass(message);
        } catch (Exception e) {
            fail();
            e.printStackTrace();
        }
        return number;
    }

    /**
     * Tests validation of an email input.
     * @param text The email string to validate
     * @param message The message to display for the test result
     * @return The validated email string, or null if invalid
     */
    public String testEmail(String text, String message) {
        String email = null;
        try {
            validation.validEmail(text);
            email = text;
            pass(message);
        } catch (InvalidInputTypeException | ShortInputException e) {
            pass(message);
        } catch (Exception e) {
            fail();
            e.printStackTrace();
        }
        return email;
    }

    /**
     * Tests validation of a name input.
     * @param text The name string to validate
     * @param message The message to display for the test result
     * @return The validated name string, or null if invalid
     */
    public String testName(String text, String message) {
        String name = null;
        try {
            validation.validString(text);
            name = text;
            pass(message);
        } catch (InvalidInputTypeException | ShortInputException e) {
            pass(message);
        } catch (Exception e) {
            fail();
            e.printStackTrace();
        }
        return name;
    }

    /**
     * Marks a test as passed and increments the success counter.
     * @param msg The message describing the test result
     */
    private void pass(String msg) {
        successes++;
        green("PASS: " + msg);
    }

    /**
     * Marks a test as failed and increments the failure counter.
     */
    private void fail() {
        failures++;
        red("FAIL: " + "Unexpected error occurred.");
    }
}
