package comp2450.UI;

import comp2450.exception.*;
import comp2450.model.MediaCategory;
import comp2450.model.MediaType;
import comp2450.model.ResourcesType;
import comp2450.logic.LibraryFunctions;
import comp2450.logic.LibrarySystemLogic;
import comp2450.logic.PathFinder;
import comp2450.logic.UserInputValidation;
import comp2450.model.*;
import comp2450.persistence.json.MediaPersistenceJson;
import comp2450.persistence.json.MemberPersistenceJson;
import comp2450.persistence.json.ResourcesPersistenceJson;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * LibraryInterface handles user interaction for the library system.
 * It manages member login, account creation, input validation, and navigation through system options.
 */

public class LibraryInterface {

    private final CommonOutput output;
    private final UserInputValidation validation;
    private final LibrarySystemLogic librarySystemLogic;
    private final EnumStorage storage;
    private  final MediaPersistenceJson mediaPersistence;
    private final MemberPersistenceJson memberPersistence;
    private final ResourcesPersistenceJson resourcesPersistence;
    private final Scanner s;

    /*
            * Constructs a new LibraryInterface and initializes its components.
     */

    public LibraryInterface(CommonOutput output, UserInputValidation validation,
                            LibrarySystemLogic librarySystemLogic, EnumStorage storage,
                            MediaPersistenceJson mediaPersistence, MemberPersistenceJson memberPersistence,
                            ResourcesPersistenceJson resourcesPersistence, Scanner s) {
        this.output = output;
        this.validation = validation;
        this.librarySystemLogic = librarySystemLogic;
        this.storage = storage;
        this.mediaPersistence = mediaPersistence;
        this.memberPersistence = memberPersistence;
        this.resourcesPersistence = resourcesPersistence;
        this.s = s;
    }

    /**
     * Displays the starting menu and handles user selection for login, account creation, or exit.
     *
     */

    public void startingTask() {
        boolean valid = false;
        while (!valid) {
            output.startingPoint();
            String option = s.nextLine().trim();
            try {
                validation.numbersValidation(option, 3);
                memberCreation(option);
                valid = true;
            } catch (InvalidOptionSelected | InvalidInputTypeException e) {
                System.out.println( e.getMessage());
            }
        }
    }

    /**
     * Routes the user to login, account creation, or exit based on their input.
     *
     * @param userInput the user's menu selection
     */

    private void memberCreation(String userInput) {
        librarySystemLogic.getLibrarySystem().setMembers(memberPersistence.loadAllMember());
        if (userInput.equals("1")){
            login();
        }if (userInput.equals("2")){
            createMember();
        }
        if (userInput.equals("3")){
            System.out.println("Program Ended");
        }
    }

    /**
     * Prompts the user to create a new member account and logs them in.
     *
     */

    private void createMember() {
        String email = promptEmail();
        System.out.println("Enter your " + "first name:");
        String firstName = promptName();
        System.out.println("Enter your "  + "last name:");
        String lastName = promptName();
        if (librarySystemLogic.addMember(new Member(email,firstName,lastName))){
            memberPersistence.saveMember(new Member(email, firstName, lastName));
            System.out.println("✅Account created for: " + firstName + " " + lastName + " (" + email + ")");

        }else {
            System.out.println("⚠️ This email \"" + email + "\" exists on our system.");
        }
        System.out.println("✅Proceeding to login...");
        login();

    }

    /**
     * Prompts the user to enter a valid email address.
     *
     * @return a validated email string
     */

    private String promptEmail() {
        while (true) {
            System.out.println("Enter your email address:");
            String input = s.nextLine().trim();
            try {
                validation.validEmail(input);
                return input;
            } catch (ShortInputException | InvalidInputTypeException e) {
                System.out.println( e.getMessage());
            }
        }
    }

    /**
     * Prompts the user to enter a valid name (first or last).
     *
     * @return a validated name string
     */

    private String promptName() {
        while (true) {
            String input = s.nextLine().trim();
            try {
                validation.validString(input);
                return input;
            } catch (ShortInputException | InvalidInputTypeException e) {
                System.out.println (e.getMessage());
            }
        }
    }

    /**
     * Attempts to log in a member using their email address.
     * If successful, proceeds to library choices; otherwise, prompts retry.
     *
     */

    private void login() {
        System.out.print("Enter your email: ");
        String email = s.nextLine().trim();
        Member member = librarySystemLogic.getMember(email);
        if (member != null){
            libraryChoices(member);
        }else {
            System.out.println("❌ Oops! " + email + " is not registered in our system.");
            reLogin();
        }
    }

    /**
     * Prompts the user to retry login or return to the main menu.
     *
     */

    private void reLogin(){
        boolean validResponse = false;

        System.out.println("Please type 'yes' to try again " +
                "or 'no' to return to the main menu.");
        while (!validResponse) {
            String response = s.nextLine().trim().toLowerCase();
            if (response.isEmpty()) {
                System.out.println("⚠️ Input cannot be empty. Please type 'yes' or 'no'.");
            }else if (response.equalsIgnoreCase("yes") || response.charAt(0) == 'y') {
                login();
                validResponse = true;
            }else if (response.equalsIgnoreCase("no") || response.charAt(0) == 'n') {
                startingTask();
                validResponse = true;
            }else {
                System.out.println("⚠️ Invalid input. Please type 'yes' or 'no'.");
            }

        }
    }

    /**
     * Displays library options for a logged-in member.
     * (Method stub — implement as needed.)
     *
     * @param member the logged-in member
     */

    private void libraryChoices(Member member) {
        boolean valid = false;
        while (!valid) {
            ArrayList<String> arrayList = output.availableLibraries(librarySystemLogic.showAvailableLibraries());
            String option = s.nextLine().trim();
            try {
                validation.numbersValidation(option, arrayList.size());
               library(arrayList.get(stringConversion(option)-1), member);
                valid = true;
            } catch (InvalidOptionSelected | InvalidInputTypeException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    /**
     * Handles the main interaction loop for a specific library.
     * Allows the member to borrow media, return media, book resources, find paths, or logout.
     *
     * @param libraryName the name of the library
     * @param member the currently logged-in member
     */

    private void library(String libraryName, Member member) {
        LibraryFunctions libraryFunctions= new LibraryFunctions(
                librarySystemLogic.library(libraryName),member);
        librarySystemLogic.library(libraryName).setMedia(mediaPersistence.loadAllMedia());
        librarySystemLogic.library(libraryName).setResources(resourcesPersistence.loadAllResources());
        boolean valid = false;

        while (!valid){
            System.out.println();
            output.libraryActivities(libraryName);
            String option = s.nextLine().trim();
            try {
                validation.numbersValidation(option,5);
                switch (option){
                    case "1":
                        borrowMedia(libraryFunctions,member);
                        break;
                    case "2":
                        returnMedia(libraryFunctions,member);

                        break;
                    case "3":
                        bookResource(libraryFunctions);
                        break;
                    case "4":
                            findPath(libraryFunctions);
                        break;
                    case "5":
                        logout(libraryName);
                       startingTask();
                        valid = true;
                        break;

                }

            } catch (InvalidOptionSelected | InvalidInputTypeException e) {
                System.out.println(e.getMessage());
            }
        }


    }

    /**
     * Prompts the user to choose between finding a path to resources or media.
     *
     * @param libraryFunctions the library logic handler
     */

    private void findPath(LibraryFunctions libraryFunctions) {
        output.path();
        int option = chosenNumber(3);
        if (option == 1){
            resourcesPath(libraryFunctions);
        }if (option == 2){
            mediaPath(libraryFunctions);
        }
    }

    /**
     * Guides the user through selecting a media type and category,
     * then visualizes the path to the selected media item.
     *
     * @param libraryFunctions the library logic handler
     */

    private void mediaPath(LibraryFunctions libraryFunctions) {

        ArrayList<MediaCategory> mediaCategories = storage.mediaCategories();
        ArrayList<MediaType> mediaTypes = storage.mediaTypes();
        output.printMediaTypes(mediaTypes);
        int type = chosenNumber(mediaTypes.size());
        output.printMediaCategory(mediaCategories);
        int category = chosenNumber(mediaCategories.size());

        MediaCategory mediaCategory = mediaCategories.get(category-1);
        MediaType mediaType = mediaTypes.get(type-1);

        Coordinate location = getCoordinate(libraryFunctions.specificMediaCategory(mediaType, mediaCategory));
        if (location==null){
            return;
        }
        displayPath(libraryFunctions,location, mediaCategory.toString());
    }

    /**
     * Uses the PathFinder to compute and visualize the path to a destination.
     *
     * @param libraryFunctions the library logic handler
     * @param location the destination coordinate
     * @param name the name of the destination
     */

    private void displayPath(LibraryFunctions libraryFunctions, Coordinate location, String name) {
        PathFinder pathFinder = new PathFinder(libraryFunctions.getMap());
        ArrayList<Coordinate> path;
        try {
            path = pathFinder.findPath(new Coordinate(0, 0), location);
            output.visualizePath(libraryFunctions.getMap(),path,name,location);

        } catch (InvalidCoordinateException e) {
            System.out.println(e.getMessage());
        }
    }

    /**
     * Prompts the user to select a media item and returns its coordinate.
     *
     * @param media the list of media items to choose from
     * @return the coordinate of the selected media item, or null if the list is empty
     */

    private Coordinate getCoordinate(ArrayList<Media> media) {
        while (true) {
            output.printMediaInfo(media);
            if (media.isEmpty()){
                return null;
            }
            String option = s.nextLine().trim();
            try {
                validation.numbersValidation(option, media.size());
                return media.get(stringConversion(option)-1).getCoordinate();

            } catch (InvalidOptionSelected | InvalidInputTypeException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    /**
     * Guides the user through selecting a resource type and visualizes the path to it.
     *
     * @param libraryFunctions the library logic handler
     */

    private void resourcesPath(LibraryFunctions libraryFunctions) {
        ArrayList<ResourcesType> resourcesTypes = storage.resourcesType();
        output.printResourcesType(resourcesTypes);
        int option = chosenNumber(resourcesTypes.size());
        ResourcesType resourcesType = resourcesTypes.get(option-1);

        ArrayList<Resources> resources = libraryFunctions.showSpecificResource(resourcesType);
        output.resources(resources, String.valueOf(resourcesType));
        int option1 = chosenNumber(resources.size());
        Resources resources1 = resources.get(option1 - 1);
        displayPath(libraryFunctions,resources1.getCoordinate(), resources1.getName());

    }

    /**
     * Guides the user through booking a resource (e.g., computer or room).
     *
     * @param libraryFunctions the library logic handler
     */

    private void bookResource(LibraryFunctions libraryFunctions) {
        ArrayList<ResourcesType> resourcesTypes = storage.resourcesType();
        output.printResourcesType(resourcesTypes);
        int option = chosenNumber(resourcesTypes.size());
        if (option == 1){
            computer(libraryFunctions,resourcesTypes.get(0));
        }
        if (option == 2){
            rooms(libraryFunctions,resourcesTypes.get(1));
        }
    }

    /**
     * Handles room booking logic.
     *
     * @param libraryFunctions the library logic handler
     * @param resourcesType the type of room resource
     */

    private void rooms(LibraryFunctions libraryFunctions,
                       ResourcesType resourcesType) {
        ArrayList<Resources> resources = libraryFunctions.showSpecificResource(resourcesType);
        output.resources(resources, String.valueOf(resourcesType));
        int option = chosenNumber(resources.size());
        Resources resources1 = resources.get(option - 1);
        generalResources(resources1,libraryFunctions);
    }

    /**
     * Handles computer booking logic.
     *
     * @param libraryFunctions the library logic handler
     * @param resourcesType the type of computer resource
     */
    private void computer(LibraryFunctions libraryFunctions,
                           ResourcesType resourcesType) {
        ArrayList<Resources> resources = libraryFunctions.showSpecificResource(resourcesType);
        output.resources(resources, String.valueOf(resourcesType));
        int option = chosenNumber(resources.size());
        Resources resources1 = resources.get(option - 1);
        generalResources(resources1,libraryFunctions);
    }

    /**
     * Prompts the user to choose a time allocation method for booking a resource.
     *
     * @param resources1 the selected resource
     * @param libraryFunctions the library logic handler
     */

    private void generalResources(Resources resources1,
                                  LibraryFunctions libraryFunctions) {
        output.printTimeSelection();
        int option = chosenNumber(3);
        if (option == 1){
            todayTimeSlot(libraryFunctions,resources1);
        } else if (option == 2) {
            sevenDays(libraryFunctions,resources1);
        }else{
            specificRange(libraryFunctions,resources1);
        }
    }

    /**
     * Handles booking of a resource for a user-defined number of time slots after 12:30 PM.
     *and save the booking selected
     * @param libraryFunctions the library logic handler
     * @param resources1 the resource to be booked
     */

    private void specificRange(LibraryFunctions libraryFunctions, Resources resources1) {
        System.out.print("Please enter the number of time slots you'd like to see after 12:30 PM: ");
        int amount = singleNumber();
        ArrayList<TimeAllocation> timeAllocations = libraryFunctions.specificRangeSlot(resources1,amount);
        int option = commonTimeSlots(timeAllocations);
        TimeAllocation slot = timeAllocations.get(option - 1);
        LocalDateTime start = libraryFunctions.getStartDate(slot);
        LocalDateTime end = libraryFunctions.getEndDate(slot);
        Resources resources = libraryFunctions.bookResources(resources1.getName(), start, end);
        resourcesPersistence.saveResources(resources);
        output.userResourceBooking(slot,resources1.getName());
    }

    /**
     * Handles booking of a resource for any available time slot over the next 7 days.
     *and save the booking selected
     * @param libraryFunctions the library logic handler
     * @param resources1 the resource to be booked
     */

    private void sevenDays(LibraryFunctions libraryFunctions, Resources resources1) {
        ArrayList<TimeAllocation> timeAllocations = libraryFunctions.sevenDaysTimeSlots(resources1);
        int option = commonTimeSlots(timeAllocations);
        TimeAllocation slot = timeAllocations.get(option - 1);
        LocalDateTime start = libraryFunctions.getStartDate(slot);
        LocalDateTime end = libraryFunctions.getEndDate(slot);
        Resources resources = libraryFunctions.bookResources(resources1.getName(), start, end);
        resourcesPersistence.saveResources(resources);
        output.userResourceBooking(slot,resources1.getName());
    }

    /**
     * Handles booking of a resource for today, if current time is before 3:30 PM.
     *and save the booking selected
     * @param libraryFunctions the library logic handler
     * @param resources1 the resource to be booked
     */

    private void todayTimeSlot(LibraryFunctions libraryFunctions,
                               Resources resources1) {
        if (LocalTime.now().isAfter(LocalTime.of(15,30))){
            System.out.println("❌ Sorry! Resource bookings are not allowed after 3:30 PM.");
            return;
        }
        ArrayList<TimeAllocation> timeAllocations = libraryFunctions.filterUnavailableTimeSlots(resources1);
        if (timeAllocations.isEmpty()){
            System.out.println("❌ Sorry! This Resource has been booked for the rest of today");
            return;
        }
        int option = commonTimeSlots(timeAllocations);
        TimeAllocation slot = timeAllocations.get(option - 1);
        LocalDateTime start = libraryFunctions.getStartDate(slot);
        LocalDateTime end = libraryFunctions.getEndDate(slot);
        Resources resources = libraryFunctions.bookResources(resources1.getName(), start, end);
        resourcesPersistence.saveResources(resources);
        output.userResourceBooking(slot,resources1.getName());

    }

    /**
     * Displays available time slots and prompts the user to select one.
     *
     * @param timeAllocations the list of available time slots
     * @return the selected slot index (1-based)
     */

    private  int commonTimeSlots(ArrayList<TimeAllocation> timeAllocations){
        output.displaySlots(timeAllocations);
        return chosenNumber( timeAllocations.size());
    }


    /**
     * Displays the member's borrowed media and initiates the return process and save the changes.
     *
     * @param libraryFunctions the library logic handler
     * @param member the member returning media
     */

    private void returnMedia(LibraryFunctions libraryFunctions, Member member) {
       output.memberBorrowedItems(member.getBorrowedMedia());
        if (member.getBorrowedMedia().isEmpty()){
            return;
        }
        ArrayList<String> borrowedMedia = member.getBorrowedMedia();
        int option = chosenNumber(borrowedMedia.size());
        Object[] media;
        try {
            media = libraryFunctions.returnMedia(
                    borrowedMedia.get(option - 1));
            memberPersistence.saveMember((Member) media[1]);
            mediaPersistence.saveMedia((Media) media[0]);
            review(libraryFunctions, (Media) media[0],member);
        } catch (MediaNotFound e) {
            System.out.println("Unexpected error occurred");
        }


    }


    /**
     * Prompts the user to choose whether to add a review, read reviews, or skip.
     *
     * @param libraryFunctions the library logic handler
     * @param media the returned media item
     * @param member the member who returned the item
     */

    private void review(LibraryFunctions libraryFunctions, Media media, Member member) {
       output.review();
       int option = chosenNumber(3);
       if (option == 1){
           addReview(member,media.getName(),libraryFunctions);
       } else if (option == 2) {
           readReview(media);
       }else{
           System.out.println("✅ Thank you for returning \"" +
                   media.getName() + "\".");

       }

    }

    /**
     * Displays all reviews associated with a media item.
     *
     * @param media the media item whose reviews are to be displayed
     */

    private void readReview( Media media) {
        output.printReview(media.getReview());
    }

    /**
     * Prompts the user to write a review for a media item and submits it and save the review.
     *
     * @param member the member submitting the review
     * @param mediaName the name of the media item
     * @param libraryFunctions the library logic handler
     */

    private void addReview(Member member, String mediaName,
                           LibraryFunctions libraryFunctions) {
        System.out.println("📝 Enter your review for \"" + mediaName + "\":");
        String message = promptName();

        Review review = new Review(message, mediaName, member);
        Media media = libraryFunctions.addReview(mediaName, review);
        mediaPersistence.saveMedia(media);

        System.out.println("✅ Thank you for your review! It has been successfully submitted.");
    }

    /**
     * Guides the user through selecting a media category and type,
     * then initiates the borrowing process.
     *
     * @param libraryFunctions the library logic handler
     * @param member the member borrowing media
     */

    private void borrowMedia(LibraryFunctions libraryFunctions, Member member) {
        ArrayList<MediaCategory> mediaCategories = storage.mediaCategories();
        ArrayList<MediaType> mediaTypes = storage.mediaTypes();

        output.printMediaTypes(mediaTypes);
        int type = chosenNumber(mediaTypes.size());

        output.printMediaCategory(mediaCategories);
        int category = chosenNumber(mediaCategories.size());

        MediaCategory mediaCategory = mediaCategories.get(category-1);
        MediaType mediaType = mediaTypes.get(type-1);

        String mediaName = availableMedia(libraryFunctions.specificMediaCategory(mediaType, mediaCategory));
            if (mediaName.isEmpty()){
                return;
            }
         borrowMedia(mediaName,libraryFunctions,member);
    }

    /**
     * Handles borrowing logic for a specific media item, including waitlist and offender checks and save member
     * and media
     * @param mediaName the name of the media item
     * @param libraryFunctions the library logic handler
     * @param member the member borrowing media
     */

    private void borrowMedia(String mediaName, LibraryFunctions libraryFunctions,Member member) {
        if (libraryFunctions.offend()){
            offender(libraryFunctions,member);
        } else if (!libraryFunctions.isAvailable(mediaName)) {
            System.out.println("📦 \"" + mediaName + "\" is currently out of stock.");
             joinWaitList(libraryFunctions,mediaName);
        } else if (libraryFunctions.isWaitlistOccupied(mediaName)) {
            System.out.println("⚠️ Oops! The available \"" + mediaName + "\" " +
                    "has been allocated to users on the waitlist.");
            priority(mediaName,libraryFunctions,member);
        }else {
            Object[] memberAndMedia = libraryFunctions.borrowMedia(mediaName);
            memberPersistence.saveMember((Member) memberAndMedia[0]);
            mediaPersistence.saveMedia((Media) memberAndMedia[1]);
            System.out.println("✅ \"" + mediaName + "\" has been successfully checked out.");
        }

    }

    /**
     * Handles priority borrowing for members at the front of the waitlist and save member
     *  and media
     * @param mediaName the name of the media item
     * @param libraryFunctions the library logic handler
     * @param member the member attempting to borrow
     */

    private void priority(String mediaName, LibraryFunctions libraryFunctions, Member member) {
        MemberWaitlist waitlist = libraryFunctions.firstOnWaitlist(mediaName);
        if (member.getEmail().equals(waitlist.getMember().getEmail())){
            System.out.print("You are next on the waitlist, would you like to borrow the book(yes/no): ");
            boolean valid = false;
            while (!valid) {
                String response = s.nextLine().trim().toLowerCase();
                if (response.isEmpty()) {
                    System.out.println("⚠️ Invalid input. Please type 'yes' or 'no'.");
                }else if (response.equalsIgnoreCase("yes") || response.charAt(0) == 'y') {

                     libraryFunctions.removeFirstOnWaitlist(mediaName);
                    Object[] member1 = libraryFunctions.borrowMedia(mediaName);
                    memberPersistence.saveMember((Member) member1[0]);
                    mediaPersistence.saveMedia((Media) member1[1]);

                    System.out.println("✅ \"" + mediaName + "\" has been successfully checked out.");
                    valid=true;

                }else if (response.equalsIgnoreCase("no") || response.charAt(0) == 'n') {
                    Media media = libraryFunctions.removeFirstOnWaitlist(mediaName);
                    mediaPersistence.saveMedia(media);
                    System.out.println("You have been removed from the waitlist");
                    valid=true;
                }else {
                    System.out.print("⚠️ Invalid input. Please type 'yes' or 'no':");
                }

            }
        }else {
            joinWaitList(libraryFunctions,mediaName);
        }

    }

    /**
     * Prompts the user to join the waitlist for a media item and save the media.
     *
     * @param libraryFunctions the library logic handler
     * @param mediaName the name of the media item
     */

    private void joinWaitList( LibraryFunctions libraryFunctions, String mediaName) {
        boolean valid = false;
        System.out.print("Would you like to join the waitlist? (yes/no): ");
        while (!valid) {
            String response = s.nextLine().trim().toLowerCase();
            if (response.isEmpty()) {
                System.out.println("⚠️ Input cannot be empty. Please type 'yes' or 'no'.");
            }else if (response.equalsIgnoreCase("yes") || response.charAt(0) == 'y') {
                Media media = libraryFunctions.joinWaitList(mediaName);
                mediaPersistence.saveMedia(media);
                System.out.println("You have successfully added yourself to " + mediaName + " waitlist");
                valid=true;
            }else if (response.equalsIgnoreCase("no") || response.charAt(0) == 'n') {
                valid=true;
            }else {
                System.out.print("⚠️ Invalid input. Please type 'yes' or 'no':");
            }

        }

    }

    /**
     * Prompts the user to return a media item if they have exceeded borrowing limits.
     *
     * @param libraryFunctions the library logic handler
     * @param member the member who has borrowed too many items
     */

    private void offender( LibraryFunctions libraryFunctions, Member member){
        boolean valid = false;
        System.out.println("📦 You need to return at least one of the media items you've borrowed.");
        System.out.println("Would you like to proceed with returning an item? (yes/no): ");
        while (!valid) {
            String response = s.nextLine().trim().toLowerCase();
            if (response.isEmpty()){
                System.out.println("⚠️ Input cannot be empty. Please type 'yes' or 'no'.");
            }else if (response.equalsIgnoreCase("yes") || response.charAt(0) == 'y') {
               returnMedia(libraryFunctions,member);
               valid=true;
            }else if (response.equalsIgnoreCase("no") || response.charAt(0) == 'n') {
                valid=true;
            }else {
                System.out.println("⚠️ Invalid input. Please type 'yes' or 'no'.");
            }

        }
       
    }

    /**
     * Prompts the user to select a number within a given range.
     *
     * @param max the maximum valid number
     * @return the validated number
     */

    private int chosenNumber( int max) {
        while (true) {
            String option = s.nextLine().trim();
            try {
                return validation.numbersValidation(option, max);
            } catch (InvalidOptionSelected | InvalidInputTypeException e) {
                System.out.println( e.getMessage());
            }
        }
    }

    /**
     * Prompts the user to enter a single number.
     *
     * @return the validated number
     */

    private int singleNumber() {
        while (true) {
            String option = s.nextLine().trim();
            try {
                return validation.numbersValidation(option);
            } catch (InvalidInputTypeException e) {
                System.out.println( e.getMessage());
            }
        }
    }

    /**
     * Displays available media and prompts the user to select one.
     *
     * @param media the list of media items
     * @return the name of the selected media item, or empty string if none available
     */

    private String availableMedia(ArrayList<Media> media) {
        while (true) {
            output.printMediaInfo(media);
            if (media.isEmpty()){
                return "";
            }
            String option = s.nextLine().trim();
            try {
                validation.numbersValidation(option, media.size());
                return media.get(stringConversion(option)-1).getName();

            } catch (InvalidOptionSelected | InvalidInputTypeException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    /**
     * Displays a logout message for the specified library.
     *
     * @param libraryName the name of the library
     */

    private void logout(String libraryName) {
        System.out.println("You've been logged out of " + libraryName + " library." +
                " See you next time!");

    }

    /**
     * Converts a numeric string to an integer.
     *
     * @param number the string to convert
     * @return the integer value
     */

    private int stringConversion(String number){
        return Integer.parseInt(number);
    }
}
