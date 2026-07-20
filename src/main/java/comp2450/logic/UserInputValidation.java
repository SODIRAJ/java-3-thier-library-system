package comp2450.logic;

import comp2450.exception.InvalidInputTypeException;
import comp2450.exception.InvalidOptionSelected;
import comp2450.exception.ShortInputException;

/**
 * Provides validation methods for user input such as numbers, strings, and email formats.
 */
public class UserInputValidation {

    /**
     * Validates a numeric input string against a maximum expected value.
     * Ensures the input is a digit, non-empty, and within the valid range.
     *
     * @param userInput        the input string to validate
     * @param maximumExpected  the maximum allowed value
     * @return the validated integer value
     * @throws InvalidOptionSelected       if the number is out of range
     * @throws InvalidInputTypeException   if the input is not a valid digit or is empty
     */
    public int numbersValidation(String userInput, int maximumExpected)
            throws InvalidOptionSelected, InvalidInputTypeException {
        userInput = userInput.trim();
        if (!checkDigits(userInput)) {
            throw new InvalidInputTypeException("❌ Invalid input: Please enter a numeric digit.");
        }

        if (userInput.isEmpty()) {
            throw new InvalidInputTypeException("❌ Input cannot be empty. Please enter a valid number.");
        }

        int value = Integer.parseInt(userInput);
        if (value > 0 && value <= maximumExpected) {
            return value;
        }

        if (maximumExpected < 2){
            throw new InvalidOptionSelected("⚠️ Please enter 1.");
        }
        throw new InvalidOptionSelected("⚠️ Please enter a number between 1 and " + maximumExpected + ".");
    }

    /**
     * Validates an email string for basic format and length requirements.
     *
     * @param email the email input to validate
     * @throws ShortInputException       if the email is too short
     * @throws InvalidInputTypeException if the email is empty or improperly formatted
     */
    public void validEmail(String email) throws ShortInputException, InvalidInputTypeException {
        email = email.trim();
        if (email.isEmpty()) {
            throw new InvalidInputTypeException("❌ Email input cannot be empty. Please enter a valid email");
        }

        if (email.length() < 8) {
            throw new ShortInputException("⚠️ Please enter an email with at least eight characters.");
        }

        if (!email.contains("@") || !email.contains(".")) {
            throw new InvalidInputTypeException("⚠️ Invalid email format. Please include '@' and a domain (.gmail.com).");
        }

    }

    /**
     * Validates a general string input for non-null and minimum length.
     *
     * @param text the input string to validate
     * @throws InvalidInputTypeException if the input is null or empty
     * @throws ShortInputException       if the input is shorter than two characters
     */
    public void validString(String text) throws InvalidInputTypeException, ShortInputException {
        text = text.trim();
        if (!checkString(text)) {
            throw new InvalidInputTypeException("❌ Invalid input: Please enter only letters.");
        }

        if (text.isEmpty()) {
            throw new InvalidInputTypeException("❌ Input cannot be empty. Please enter a valid text.");
        }

        if (text.length() < 2) {
            throw new ShortInputException("⚠️ Please enter at least two characters.");
        }

    }

    /**
     * Checks if the input string contains only digit characters.
     *
     * @param userInput the input string to check
     * @return true if all characters are digits, false otherwise
     */
    private boolean checkDigits(String userInput) {
        for (int i = 0; i < userInput.length(); i++) {
            if (!Character.isDigit(userInput.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private boolean checkString(String userInput) {
        for (int i = 0; i < userInput.length(); i++) {
            if (!Character.isLetter(userInput.charAt(i)) && !Character.isWhitespace(userInput.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Validates a numeric input string without range constraints.
     * Ensures the input is a digit and non-empty.
     *
     * @param userInput the input string to validate
     * @return the parsed integer value
     * @throws InvalidInputTypeException if the input is not a digit or is empty
     */
    public int numbersValidation(String userInput) throws InvalidInputTypeException {
        userInput = userInput.trim();
        if (!checkDigits(userInput)) {
            throw new InvalidInputTypeException("❌ Invalid input: Please enter a numeric digit.");
        }
        if (userInput.isEmpty()) {
            throw new InvalidInputTypeException("❌ Input cannot be empty. Please enter a valid number.");
        }
        return Integer.parseInt(userInput);
    }
}