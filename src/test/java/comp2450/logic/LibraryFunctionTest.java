package comp2450.logic;

import comp2450.UI.EnumStorage;
import comp2450.exception.InvalidCoordinateException;
import comp2450.model.*;

import java.time.LocalTime;
import java.util.ArrayList;

import static comp2450.UI.OutputTools.green;
import static comp2450.UI.OutputTools.red;
/**
 * Runs a suite of tests for library functions, tracking successes and failures.
 */

public class LibraryFunctionTest {
    private  int successes;
    private  int failures;

    /**
     * Executes all library function tests using the provided system logic.
     * @param systemLogic The library system logic to test against
     * @return TestResults containing the number of successes and failures
     */
    public TestResults runTests(LibrarySystemLogic systemLogic){
        ValidationTest test = new ValidationTest();
        EnumStorage storage = new EnumStorage();

        LibraryFunctions functions1 = new LibraryFunctions(systemLogic.library("St Vital"),systemLogic.getMember("sdq@gmail.com"));

            testResourcesLogic(test,functions1,storage);


        testMediaLogic(test,functions1,storage,systemLogic.getMember("sdq@gmail.com"));


        successes += test.result().successes();
        failures += test.result().failures();
    return  new TestResults(successes,failures);
    }

    /**
     * Tests media-related logic including edge cases and valid paths.
     * @param harness The validation test harness
     * @param functions The library functions instance
     * @param storage Enum storage for media types and categories
     * @param member The member used for testing media operations
     */

    private  void testMediaLogic(ValidationTest harness, LibraryFunctions functions, EnumStorage storage, Member member){
        ArrayList<MediaType> mediaTypes = storage.mediaTypes();
        ArrayList<MediaCategory> mediaCategory = storage.mediaCategories();

        //edge cases
        testInvalidIndex("-1", mediaTypes,harness);
        testInvalidIndex(String.valueOf(mediaTypes.size()), mediaTypes,harness);
        testInvalidIndex("abs", mediaTypes,harness);
        testInvalidIndex("  ", mediaCategory,harness);
        testInvalidIndex("", mediaCategory,harness);
        testInvalidIndex("100", mediaCategory,harness);

        //happy path
        MediaType type1 = mediaTypes.get(0);
        MediaType type2 = mediaTypes.get(mediaTypes.size()/2);
        MediaType type3 = mediaTypes.get(mediaTypes.size()-1);
        MediaCategory category1 = mediaCategory.get(0);
        MediaCategory category2 = mediaCategory.get(mediaCategory.size()/2);
        MediaCategory category3 = mediaCategory.get(mediaCategory.size()-1);
        specificMediaType(category1,type1,functions,member);
        specificMediaType(category2,type2,functions,member);
        specificMediaType(category3,type3,functions,member);



    }


    /**
     * Tests specific media type and category combinations.
     * @param category The media category
     * @param mediaType The media type
     * @param functions The library functions instance
     * @param member The member used for testing
     */

    private  void specificMediaType(MediaCategory category, MediaType mediaType,
                                    LibraryFunctions functions, Member member){
        ArrayList<Media> media = functions.specificMediaCategory(mediaType, category);
        Media media1 = media.get(media.size()-1);

       singleMedia(member,functions,media1);



    }
    /**
     * Tests single media operations including availability, waitlist, and pathfinding.
     * @param member The member interacting with the media
     * @param functions The library functions instance
     * @param media1 The media object under test
     */

    private  void singleMedia(Member member, LibraryFunctions functions, Media media1){
        testReviewLogic(member,functions,media1);

        // test for media availability
        if (functions.isAvailable(media1.getName())){
            pass("isAvailable() is working well");
        }else{
            fail("Unexpected error in my isAvailable()");
        }

        while (functions.isAvailable(media1.getName())){
            functions.borrowMedia(media1.getName());

        }

        // test for media availability
        if (!functions.isAvailable(media1.getName())){
            pass("isAvailable() is working well");
        }else{
            fail("Unexpected error in my isAvailable()");
        }


        // test for member fault logic

        if (member.offender()){
            member.getBorrowedMedia().remove(0);
            pass("Members offence handled properly");
        }else {
            fail("Error with offender()");
        }
        if (member.getBorrowedMedia().size() >= 2){
            fail("Unexpected error at member logic");
        }


        functions.joinWaitList(media1.getName());


        // testing media waitlist
        if (functions.firstOnWaitlist(media1.getName()) == null){
            fail("Error with waitList order");
        }else {
            pass("Waitlist order is working well");
        }
        functions.removeFirstOnWaitlist(media1.getName());

        if (functions.firstOnWaitlist(media1.getName()) != null){
            fail("Error on waitlist logic");
        }else{
            pass("Waitlist order is working well");
        }


        // testing my libraryMap and pathfinder
        PathFinder pathFinder = new PathFinder(functions.getMap());
        testMediaCoordinate(pathFinder,media1);
    }

    /**
     * Tests review logic for a media item.
     * @param member The member adding reviews
     * @param functions The library functions instance
     * @param media1 The media object under test
     */

    private void testReviewLogic(Member member, LibraryFunctions functions, Media media1){


        ReviewTest reviewTest = new ReviewTest();
        ArrayList<Review> reviews = reviewTest.runTests(member, media1.getName());
        successes += reviewTest.result().successes();
        failures += reviewTest.result().failures();

        functions.addReview(media1.getName(),reviews.get(0));
        functions.addReview(media1.getName(),reviews.get(1));
        functions.addReview(media1.getName(),reviews.get(2));
        if (media1.getReview().size() != 3){
            fail("Problem with review add logic");
        }else{
            pass("Review add logic works well");
        }
    }

    /**
     * Tests resource-related logic including edge cases and valid paths.
     * @param harness The validation test harness
     * @param functions The library functions instance
     * @param storage Enum storage for resource types
     */

    private  void testResourcesLogic(ValidationTest harness, LibraryFunctions functions,  EnumStorage storage){
        ArrayList<ResourcesType> resourcesTypes = storage.resourcesType();


        //edgeCases
        testInvalidIndex("  ", resourcesTypes,harness);
        testInvalidIndex("-1",resourcesTypes,harness);
        testInvalidIndex("10",resourcesTypes,harness);
        testInvalidIndex("",resourcesTypes,harness);
        testInvalidIndex("ad",resourcesTypes,harness);


        //happy path
        ResourcesType resources1 = resourcesTypes.get(0);
        ResourcesType resources2 = resourcesTypes.get(resourcesTypes.size()-1);
       testResourcesLogic(functions.showSpecificResource(resources1),harness,functions);
        testResourcesLogic(functions.showSpecificResource(resources2),harness,functions);




    }

    /**
     * Tests resource logic for a given list of resources.
     * @param resources The list of resources
     * @param harness The validation test harness
     * @param functions The library functions instance
     */

    private void testResourcesLogic(ArrayList<Resources> resources, ValidationTest harness, LibraryFunctions functions){

        Resources resources1 = resources.get(0);
        Resources resources2 = resources.get(resources.size()/2);
        Resources resources3 = resources.get(resources.size()-1);


        // test Resources appointments
            testAppointmentLogic(functions,resources1);
            testAppointmentLogic(functions,resources2);
            testAppointmentLogic(functions,resources3);


            // test coordinate for resources and resources pathfinder

        PathFinder pathFinder = new PathFinder(functions.getMap());
        testResourcesCoordinate(pathFinder,resources1);
        testResourcesCoordinate(pathFinder,resources2);
        testResourcesCoordinate(pathFinder,resources3);


        // edge cases
        testInvalidIndex("  ", resources,harness);
        testInvalidIndex("", resources,harness);
        testInvalidIndex("ab", resources,harness);
        testInvalidIndex("-1", resources,harness);
        testInvalidIndex(String.valueOf(resources.size()), resources,harness);



    }

    /**
     * Tests appointment booking logic for a resource.
     * @param functions The library functions instance
     * @param resources1 The resource under test
     */

    private  void  testAppointmentLogic(LibraryFunctions functions, Resources resources1){

        checkAppointmentSize(resources1,0);
        int sum = 0;

        // a day time slot
        if (LocalTime.now().isBefore(LocalTime.of(15,30))){
            functions.bookResources(resources1.getName(),
                    functions.getStartDate(functions.filterUnavailableTimeSlots(resources1).get(0)),
                    functions.getEndDate(functions.filterUnavailableTimeSlots(resources1).get(0)));
            checkAppointmentSize(resources1,sum+=1);
        }

        // seven days time slots
        functions.bookResources(resources1.getName(),
                functions.getStartDate(functions.sevenDaysTimeSlots(resources1).get(0)),
                functions.getEndDate(functions.sevenDaysTimeSlots(resources1).get(0)));
        checkAppointmentSize(resources1,sum+=1);

        // specific range slot
        functions.bookResources(resources1.getName(),
                functions.getStartDate(functions.specificRangeSlot(resources1,3).get(0)),
                functions.getEndDate(functions.specificRangeSlot(resources1,3).get(0)));

        checkAppointmentSize(resources1,sum+=1);

    }

    /**
     * Checks that the appointment size matches the expected value.
     * @param resources The resource under test
     * @param value The expected appointment count
     */

    private  void checkAppointmentSize(Resources resources, int value){
        if (resources.getAppointments().size() != value){
            fail("Error in Resource appointment logic");
        }else {
            pass("This resource appointment logic works well");
        }

    }

    /**
     * Tests pathfinding logic for a resource coordinate.
     * @param pathFinder The pathfinder instance
     * @param resources1 The resource under test
     */

    private  void testResourcesCoordinate(PathFinder pathFinder, Resources resources1){

        try {
             pathFinder.findPath(new Coordinate(0, 0), resources1.getCoordinate());
            pass("my map logic is good");

        } catch (InvalidCoordinateException e) {
            fail(e.getMessage());
        }

    }

    /**
     * Tests pathfinding logic for a media coordinate.
     * @param pathFinder The pathfinder instance
     * @param media The media under test
     */

    private  void testMediaCoordinate(PathFinder pathFinder, Media media){

        try {
            pathFinder.findPath(new Coordinate(0, 0), media.getCoordinate());
            pass("my map logic is good");

        } catch (InvalidCoordinateException e) {
            fail(e.getMessage());
        }

    }

    /**
     * Tests valid index input handling.
     * @param input The input string
     * @param max The maximum allowed index
     * @param harness The validation test harness
     * @return The validated index
     */

    private  int testValidIndex(String input, int max, ValidationTest harness){
        return  harness.testSingleDigit(input,max, "Successfully rejected empty string wrong input format.");
    }

    /**
     * Tests invalid index input handling.
     * @param input The input string
     * @param list The list to test against
     * @param harness The validation test harness
     */

    private void testInvalidIndex(String input, ArrayList<?> list, ValidationTest harness) {
        try {
            list.get(testValidIndex(input, list.size() - 1, harness));
            fail("Expected IndexOutOfBoundsException for input: " + input);
        } catch (IndexOutOfBoundsException e) {
            pass("Correct exception caught for input: " + input);
        } catch (Exception e) {
            fail("Unexpected exception for input: " + input + " → " + e);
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
