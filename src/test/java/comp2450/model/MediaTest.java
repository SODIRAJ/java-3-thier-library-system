package comp2450.model;

import comp2450.exception.InvalidNameException;
import comp2450.exception.InvalidNumberException;
import comp2450.logic.TestResults;

import static comp2450.UI.OutputTools.green;
import static comp2450.UI.OutputTools.red;

/**
 * Runs tests for Media creation and validation.
 */
public class MediaTest {

    private static int successes = 0;
    private static int failures = 0;

    /**
     * Executes all Media tests including happy path and edge cases.
     * @return TestResults object containing successes and failures
     */
    public TestResults runTest() {
        System.out.println("\n\n Testing Media");

        // happy cases
        testCreateMedia("InsideLife", 2, MediaCategory.AUDIOBOOK, MediaType.CD, 0, 1);
        testCreateMedia("In", 4, MediaCategory.CHILDREN_BOOKS, MediaType.BOOK, 2, 4);

        // edge cases
        testInvalidName("  ");
        testInvalidName("");
        testInvalidName("a  ");
        testInvalidTotalCopies(-1);
        testInvalidCoordinate(-1, 0);
        testInvalidCoordinate(0, -1);
        testInvalidCoordinate(0, 0);

        return new TestResults(successes, failures);
    }

    /**
     * Tests creation of a Media object with valid inputs.
     *
     * @param name     The name of the media
     * @param copies   The total number of copies
     * @param category The media category
     * @param type     The media type
     * @param x        The location of the media
     * @param y        The location of the media
     */
    public void testCreateMedia(String name, int copies, MediaCategory category, MediaType type, int x, int y) {
        Media.MediaBuilder builder = new Media.MediaBuilder();
        try {
            Media p = builder.name(name).totalCopies(copies).mediaCategory(category).mediaType(type)
                    .coordinate(x,y).build();

            if (!p.getName().equals(name)) {
                fail("Name was not set as expected, got " + p.getName() + " expected " + name);
            } else if (p.getTotalCopies() != copies) {
                fail("Total copies is not what was expected, got " + p.getTotalCopies() + " expected " + copies);
            } else if (!p.getMediaType().equals(type)) {
                fail("Type is not what was expected, got " + p.getMediaType() + " expected " + type);
            } else if (!p.getMediaCategory().equals(category)) {
                fail("Category is not what was expected, got " + p.getMediaCategory() + " expected " + category);
            } else {
                pass("All properties in the happy path were set as expected.");
            }
        } catch (Exception e) {
            fail("Exception thrown during happy path inputs.");
            e.printStackTrace();
        }
    }

    /**
     * Tests invalid coordinates to ensure proper exception handling.
     * @param x The x-coordinate
     * @param y The y-coordinate
     */
    public void testInvalidCoordinate(int x, int y) {
        Media.MediaBuilder builder = new Media.MediaBuilder();
        try {
            builder.coordinate(x, y);
            fail("Should not have succeeded in setting " + x + " and " + y + " as coordinate");
        } catch (InvalidNumberException e) {
            pass("Successfully rejected x = " + x + " or " + y + " or both");
        } catch (Exception e) {
            fail("Some other exception was thrown.");
            e.printStackTrace();
        }
    }

    /**
     * Tests invalid media names to ensure proper exception handling.
     * @param name The invalid media name
     */
    public void testInvalidName(String name) {
        Media.MediaBuilder builder = new Media.MediaBuilder();
        try {
            builder.name(name.trim());
            fail("Should not have succeeded in setting " + "\"" + name + "\"");
        } catch (InvalidNameException e) {
            pass("Successfully rejected " + "\"" + name + "\"");
        } catch (Exception e) {
            fail("Some other exception was thrown.");
            e.printStackTrace();
        }
    }

    /**
     * Tests invalid total copies to ensure proper exception handling.
     * @param copies The invalid number of copies
     */
    public void testInvalidTotalCopies(int copies) {
        Media.MediaBuilder builder = new Media.MediaBuilder();
        try {
            builder.totalCopies(copies);
            fail("Should not have succeeded in setting " + "\"" + copies + "\"");
        } catch (InvalidNumberException e) {
            pass("Successfully rejected " + "\"" + copies + "\"");
        } catch (Exception e) {
            fail("Some other exception was thrown.");
            e.printStackTrace();
        }
    }

    /**
     * Marks a test as passed and increments the success counter.
     * @param message The message describing the test result
     */
    private void pass(String message) {
        successes++;
        green("PASS: " + message);
    }

    /**
     * Marks a test as failed and increments the failure counter.
     * @param message The message describing the test result
     */
    private void fail(String message) {
        failures++;
        red("FAIL: " + message);
    }
}
