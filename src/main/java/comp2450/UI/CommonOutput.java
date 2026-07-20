package comp2450.UI;

import comp2450.model.MediaCategory;
import comp2450.model.MediaType;
import comp2450.model.ResourcesType;
import comp2450.model.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Provides reusable output methods for displaying prompts and lists
 * in the Winnipeg Library System interface.
 */
public class CommonOutput {

    /**
     * Prints a numbered list of items.
     *
     * @param list the list of items to print
     */
    public void printLists(ArrayList<?> list) {
        for (int i = 0; i < list.size(); i++) {
            System.out.println((i + 1) + " → " + list.get(i));
        }
    }

    /**
     * Prints a formatted list of media items with their names and available copies.
     *
     * @param list the list of media items
     */
    public void printMediaInfo(ArrayList<Media> list) {
        if (list.isEmpty()){
            System.out.println("Ensure you map the books to the correct category:\n" +
                    " - CHILDREN_BOOKS\n" +
                    " - SCIENCE_BOOKS\n" +
                    " - HISTORY_BOOKS\n" +
                    "And map CDs or cassette tapes to:\n" +
                    " - AUDIOBOOK\n" +
                    " - EDUCATIONAL\n" +
                    " - LANGUAGE\n" +
                    " - PODCAST");
            return;
        }
        System.out.printf("%-5s %-50s %-100s%n", "No.", "Name", "Amount Available");
        for (int i = 0; i < list.size(); i++) {
            System.out.printf("%-5d %-50s %-100s%n", i + 1, list.get(i).getName(), list.get(i).getTotalCopies());
        }
    }

    /**
     * Displays the initial welcome message and main menu options.
     */
    public void startingPoint() {
        System.out.println("📚 Welcome to the Winnipeg Library System!");
        System.out.println("Please select an option by entering the corresponding number:");
        System.out.println("1 → Already a member? Log in.");
        System.out.println("2 → New here? Enter 2 to create an account.");
        System.out.println("3 → Exit.");
    }

    /**
     * Displays available libraries and returns their names.
     *
     * @param libraryHashMap the map of library names to Library objects
     * @return the list of library names
     */
    public ArrayList<String> availableLibraries(HashMap<String, Library> libraryHashMap) {
        ArrayList<String> libraryNames = new ArrayList<>();
        System.out.println("🏛️ Available Libraries:");
        int i = 1;
        for (String name : libraryHashMap.keySet()) {
            System.out.println(i + " → " + name);
            libraryNames.add(name);
            i++;
        }
        choice("library");
        return libraryNames;
    }

    /**
     * Prompts the user to select an item of the given type.
     *
     * @param type the type of item to select
     */
    private void choice(String type) {
        System.out.print("Please select a " + type + " by entering the number corresponding to your choice:");
    }

    /**
     * Displays available media categories.
     *
     * @param mediaCategories the list of media categories
     */
    public void printMediaCategory(ArrayList<MediaCategory> mediaCategories) {
        System.out.println("🎞️ Available Media Categories:");
        printLists(mediaCategories);
        choice("category");
    }

    /**
     * Displays available resource types.
     *
     * @param mediaCategories the list of resource types
     */
    public void printResourcesType(ArrayList<ResourcesType> mediaCategories) {
        System.out.println("📚 Available Resource Types:");
        printLists(mediaCategories);
        choice("type");
    }

    /**
     * Displays available media types.
     *
     * @param mediaCategories the list of media types
     */
    public void printMediaTypes(ArrayList<MediaType> mediaCategories) {
        System.out.println("🎞️ Available Media Types:");
        printLists(mediaCategories);
        choice("type");
    }

    /**
     * Displays the activity menu for a selected library.
     *
     * @param name the name of the library
     */
    public void libraryActivities(String name) {
        System.out.println("🏛️ Welcome to " + name + " Library!");
        System.out.println("Please choose one of the following options by entering its number:");
        System.out.println("1 → Borrow a media item");
        System.out.println("2 → Return a media item");
        System.out.println("3 → Book a resource");
        System.out.println("4 → Path To Media/Resources");
        System.out.println("5 → Logout");
    }

    /**
     * Displays the list of borrowed items for a member.
     *
     * @param borrowedItems the list of borrowed item titles
     */
    public void memberBorrowedItems(ArrayList<String> borrowedItems) {
        if (borrowedItems == null || borrowedItems.isEmpty()) {
            System.out.println("📭 You currently have no borrowed items.");
            return;
        }
        System.out.println("📚 Here is your list of borrowed items:");
        printLists(borrowedItems);
        choice("item");
    }

    /**
     * Displays review options for the user.
     */
    public void review() {
        System.out.println("📝 Would you like to read or add a review?");
        System.out.println("1 → Add Review");
        System.out.println("2 → Read Reviews");
        System.out.println("3 → Exit");
    }

    /**
     * Displays a formatted list of reviews.
     *
     * @param list the list of reviews
     */
    public void printReview(ArrayList<Review> list) {
        if (list == null || list.isEmpty()) {
            System.out.println("📭 No reviews available at the moment.");
            return;
        }

        System.out.printf("%-15s %-15s %-50s %-50s%n", "First Name", "Last Name", "Media Name", "Message");
        System.out.println();
        for (Review review : list) {
            System.out.printf("%-15s %-15s %-50s %-50s%n",
                    review.member().getFirstName(),
                    review.member().getLastName(),
                    review.materialReviewed(),
                    review.reviewInfo());
        }
    }

    /**
     * Displays available resources.txt of a specific type.
     *
     * @param resources     the list of resources.txt
     * @param resourcesType the type of resource
     */
    public void resources(ArrayList<Resources> resources, String resourcesType) {
        System.out.println("📚 Available " + resourcesType + " resources:");
        System.out.printf("%-5s %-20s\n", "No.", "Name");
        for (int i = 0; i < resources.size(); i++) {
            System.out.printf("%-5d %-20s \n", i + 1, resources.get(i).getName());
        }
        choice(resourcesType);
    }

    /**
     * Displays a list of available time slots.
     *
     * @param slots the list of time slots
     */
    public void displaySlots(List<TimeAllocation> slots) {
        System.out.println("📅 Available Time Slots:");
        for (int i = 0; i < slots.size(); i++) {
            TimeAllocation slot = slots.get(i);
            System.out.print((i+1) + " → " +
                    formatSlot(slot.date(),slot.startTime(),slot.endTime()) + "\t\t");
            if ((i+1)%3 ==0){
                System.out.println();
            }
        }
        System.out.println();
        choice("time");
    }

    /**
     * Returns a human-readable representation of a time slot.
     * <p>
     * The output includes the day, date, and time range in the format:
     * <pre>
     *   Monday, Nov 06 2025 → 08:30 AM to 09:25 AM
     * </pre>
     *
     * @param date      the calendar date of the slot
     * @param startTime the starting time of the slot
     * @param endTime   the ending time of the slot
     * @return a formatted string representing the date and time range
     */

    public String formatSlot(LocalDate date, LocalTime startTime, LocalTime endTime) {
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("EEEE, MMM dd yyyy");
        DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("hh:mm a");

        String formattedDate = date.format(dateFormat);
        String formattedStart = startTime.format(timeFormat);
        String formattedEnd = endTime.format(timeFormat);

        return String.format("%s → %s to %s", formattedDate, formattedStart, formattedEnd);
    }

    /**
     * Displays time slot selection options.
     */
    public void printTimeSelection() {
        System.out.println("🕒 Please choose a time allocation option:");
        System.out.println("1 → View available time slots for today");
        System.out.println("2 → View available time slots for the next 7 days");
        System.out.println("3 → View the next X available time slots after 12:30 PM (you'll specify X)");
    }

    /**
     * Confirms a successful resource booking.
     *
     * @param slot     the booked time slot
     * @param resource the name of the resource
     */
    public void userResourceBooking(TimeAllocation slot, String resource) {
        System.out.println("✅ Booking confirmed!");
        System.out.println("You have booked the " + resource + " for: " + formatSlot(
                slot.date(),slot.startTime(),slot.endTime()
        ));
    }


    /**
     * Visualizes a path on a copy of the original map by marking the path with '*'
     * and placing the destination's initial at its location.
     *
     * @param originalMap the original 2D character map
     * @param path the list of coordinates representing the path
     * @param name the name of the destination (used to mark the endpoint)
     * @param location the coordinate of the destination
     */
    public void visualizePath(char[][] originalMap, ArrayList<Coordinate> path,
                              String name, Coordinate location) {

        // Create a copy of the original map to preserve the original
        char[][] mapCopy = new char[originalMap.length][originalMap[0].length];

        // Display the original map
        System.out.println("Initial Map");
        for (char[] row : originalMap) {
            for (char cell : row) {
                System.out.print(cell + " ");
            }
            System.out.println();
        }

        // Copy the contents of the original map into the new map
        for (int y = 0; y < originalMap.length; y++) {
            System.arraycopy(originalMap[y], 0, mapCopy[y], 0, originalMap[0].length);
        }

        // Mark the path on the map with '*', only if the cell is walkable ('.')
        for (Coordinate c : path) {
            if (mapCopy[c.y()][c.x()] == '.') {
                mapCopy[c.y()][c.x()] = '*';
            }
        }

        // Mark the destination with the first letter of its name
        mapCopy[location.y()][location.x()] = name.charAt(0);

        // Display the updated map with the path
        System.out.println("\n\nPath to " + name);
        for (char[] row : mapCopy) {
            for (char cell : row) {
                System.out.print(cell + " ");
            }
            System.out.println();
        }
        System.out.println("""
                Legend:
                K -> Kiosk
                * → Path
                # → Wall
                . → Walking area
                """ + name.charAt(0) + " → Resources/media location");
    }

    /**
     * Displays a menu for the user to choose what type of path they want to visualize.
     */
    public void path() {
        System.out.println("Which of the following do you need a path for?");
        System.out.println("1 → Resources");
        System.out.println("2 → Media");
        System.out.println("3 → Exit");
    }
}