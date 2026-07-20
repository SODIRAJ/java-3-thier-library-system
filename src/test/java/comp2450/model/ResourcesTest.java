package comp2450.model;

import comp2450.exception.InvalidNameException;
import comp2450.exception.InvalidNumberException;
import comp2450.logic.TestResults;

import static comp2450.UI.OutputTools.green;
import static comp2450.UI.OutputTools.red;

/**
 * Runs tests for Resources creation and validation.
 */
public class ResourcesTest {
    private static int successes = 0;
    private static int failures = 0;

    /**
     * Executes all Resources tests including happy path and edge cases.
     * @return TestResults object containing successes and failures
     */
    public TestResults runTest() {
        System.out.println("\n\n Testing Resources");

        // happy path
        testCreateResources("Co", ResourcesType.COMPUTER, 0, 1);
        testCreateResources("Computer", ResourcesType.COMPUTER, 1, 2);

        // edge cases
        testInvalidName("   ");
        testInvalidName("");
        testInvalidName("a");
        testInvalidCoordinate(-1, 0);
        testInvalidCoordinate(0, -1);
        testInvalidCoordinate(0, 0);

        return new TestResults(successes, failures);
    }

    /**
     * Tests creation of a Resources object with valid inputs.
     * @param name The name of the resource
     * @param type The resource type
     * @param x The x-coordinate of the resource
     * @param y The y-coordinate of the resource
     */
    public void testCreateResources(String name, ResourcesType type, int x, int y) {
        Resources.ResourcesBuilder builder = new Resources.ResourcesBuilder();
        try {
            Resources p = builder.name(name.trim())
                    .resourcesType(type)
                    .coordinate(x, y)
                    .build();

            if (!p.getName().equals(name)) {
                fail("Name was not set as expected, got " + p.getName() + " expected " + name);
            } else if (!p.getResourceType().equals(type)) {
                fail("Type is not what was expected, got " + p.getResourceType() + " expected " + type);
            } else {
                pass("All properties in the happy path were set as expected.");
            }
        } catch (Exception e) {
            fail("Exception thrown during happy path inputs.");
            e.printStackTrace();
        }
    }

    /**
     * Tests invalid resource names to ensure proper exception handling.
     * @param name The invalid resource name
     */
    public void testInvalidName(String name) {
        Resources.ResourcesBuilder builder = new Resources.ResourcesBuilder();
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
     * Tests invalid coordinates to ensure proper exception handling.
     * @param x The x-coordinate
     * @param y The y-coordinate
     */
    public void testInvalidCoordinate(int x, int y) {
        Resources.ResourcesBuilder builder = new Resources.ResourcesBuilder();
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