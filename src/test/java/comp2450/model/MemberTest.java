package comp2450.model;

import comp2450.exception.InvalidInputTypeException;
import comp2450.exception.InvalidNameException;
import comp2450.logic.TestResults;
import comp2450.logic.LibraryFunctionTest;
import comp2450.logic.LibrarySystemLogic;
import comp2450.logic.ValidationTest;

import java.util.ArrayList;

import static comp2450.UI.OutputTools.green;
import static comp2450.UI.OutputTools.red;

/**
 * Runs tests for Member creation and validation.
 */

public class MemberTest {
    private  int successes;
    private  int failures;

    /**
     * Executes all Member tests including happy path and edge cases.
     * Also integrates LibraryFunctionTest for extended validation.
     * @param media The list of media items to set in the library
     * @param resources The list of resources to set in the library
     * @return TestResults object containing successes and failures
     */

    public TestResults runTest(ArrayList<Media> media, ArrayList<Resources> resources){
        LibrarySystemLogic librarySystemLogic = new LibrarySystemLogic();
        ValidationTest validation = new ValidationTest();

        //happyPath
        testCreateMember("sdq@gmail.com","sodiq","Raji");
        testCreateMember("sodiq@gmail.com","so","Ra");
        testMemberCreation("sdq@gmail.com","sodiq","Raji", librarySystemLogic,validation);
        testMemberCreation("sodiq@gmail.com","so","Ra", librarySystemLogic,validation);


        //edgeCases
        testInvalidEmail("sdqgmail.com");
        testInvalidLastName("s");
        testInvalidFirstName("R");
        testInvalidEmail("sdq@gmailcom");
        testInvalidLastName(" ");
        testInvalidEmail(" ");

        //Invalid borrowedItems added and offender
            successes +=validation.result().successes();
            failures += validation.result().failures();


        // setting my library resources and medias
        librarySystemLogic.library("St Vital").setResources(resources);
        librarySystemLogic.library("St Vital").setMedia(media);

            // calling my LibraryFunctionTest
        TestResults testResults =  new LibraryFunctionTest().runTests(librarySystemLogic);



        successes += testResults.successes();
        failures += testResults.failures();


        return  new TestResults(successes,failures);

    }

    /* Tests member creation and validation through the library system.
     * @param email The email of the member
     * @param lastName The last name of the member
     * @param firstName The first name of the member
     * @param librarySystem The library system logic instance
     * @par
     */
    private  void testMemberCreation(String email, String lastName,
                                     String firstName, LibrarySystemLogic librarySystem, ValidationTest validation){

       email = validation.testEmail(email, "Member created has expected");
       lastName = validation.testName(lastName, "Member created has expected");
       firstName = validation.testName(firstName, "Member created has expected");

       if (email != null && lastName != null && firstName != null){
           librarySystem.addMember(new Member(email,firstName,lastName));
           Member memberByEmail = librarySystem.getMember(email);
           if (memberByEmail.getFirstName().equals(firstName) && memberByEmail.getLastName().equals(lastName)){
               pass("Member data are same");
           }else{
               fail("Unexpected error occurred in testMemberCreation");
           }
       }


    }
    /**
     * Tests creation of a Member object with valid inputs.
     * @param email The email of the member
     * @param lastName The last name of the member
     * @param firstName The first name of the member
     */

    public  void testCreateMember(String email, String lastName, String firstName) {
        Member.MemberBuilder builder = new Member.MemberBuilder();

        try {
            Member p = builder.email(email).lastName(lastName).firstName(firstName).build();

            if (!p.getEmail().equals(email)) {
                fail("Email was not set as expected, got " + p.getEmail() + " expected " + email);
            } else if (!p.getLastName().equals(lastName) ) {
                fail("LastName is not what was expected, got " + p.getLastName() + " expected " + lastName);
            }else if (!p.getFirstName().equals(firstName)) {
                fail("FirstName is not what was expected, got " + p.getFirstName() + " expected " + firstName);
            } else {
                pass("All properties in the happy path were set as expected.");
            }
        } catch (Exception e) {
            fail("Exception thrown during happy path inputs.");
            e.printStackTrace();
        }
    }

    /**
     * Tests invalid last name input to ensure proper exception handling.
     * @param name The invalid last name
     */

    public  void testInvalidLastName(String name) {
        Member.MemberBuilder builder = new Member.MemberBuilder();

        try {
            builder.lastName(name.trim());
            fail("Should not have succeeded in setting " + name);
        } catch( InvalidNameException e ) {
            pass("Successfully rejected " + "\"" + name+"\"" );
        } catch( Exception e ) {
            fail("Some other exception was thrown.");
            e.printStackTrace();
        }
    }

    /**
     * Tests invalid first name input to ensure proper exception handling.
     * @param name The invalid first name
     */

    public  void testInvalidFirstName(String name) {
        Member.MemberBuilder builder = new Member.MemberBuilder();

        try {
            builder.lastName(name.trim());
            fail("Should not have succeeded in setting " + name);
        } catch( InvalidNameException e ) {
            pass("Successfully rejected " + "\"" + name+"\"" );
        } catch( Exception e ) {
            fail("Some other exception was thrown.");
            e.printStackTrace();
        }
    }

    /**
     * Tests invalid email input to ensure proper exception handling.
     * @param email The invalid email
     */

    public  void testInvalidEmail(String email) {
        Member.MemberBuilder builder = new Member.MemberBuilder();

        try {
            builder.email(email);
            fail("Should not have succeeded in setting " + email);
        } catch(InvalidNameException | InvalidInputTypeException e ) {
            pass("Successfully rejected "+ "\"" + email+"\"" );
        } catch( Exception e ) {
            fail("Some other exception was thrown.");
            e.printStackTrace();
        }
    }

    /**
     * Marks a test as passed and increments the success counter.
     * @param msg The message describing the test result
     */

    private  void pass(String msg) {
        successes++;
        green("PASS: " + msg);
    }

    /**
     * Marks a test as failed and increments the failure counter.
     * @param msg The message describing the test result
     */

    private  void fail(String msg) {
        failures++;
        red("FAIL: " + msg);
    }
}
