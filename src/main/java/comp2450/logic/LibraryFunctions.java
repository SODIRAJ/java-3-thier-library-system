package comp2450.logic;

import com.google.common.base.Preconditions;
import comp2450.exception.MediaNotFound;
import comp2450.model.MediaCategory;
import comp2450.model.MediaType;
import comp2450.model.ResourcesType;
import comp2450.model.*;
import comp2450.UI.TimeAllocation;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

/**
 * LibraryFunctions provides operations for managing media and resources.txt
 * within a specific library context for a given member.
 */
public class LibraryFunctions {

    private final Library library;
    private final Member member;
    private final TimeManagement management;

    /**
     * Constructs a LibraryFunctions instance for a specific library and member.
     * @param library the library context
     * @param member  the member interacting with the library
     */
    public LibraryFunctions(Library library, Member member) {
        this.library = library;
        this.member = member;
        management = new TimeManagement();
        validateLibraryFunctions();
    }

    /**
     * Adds a review to the specified media item.
     *
     * @param mediaName the name of the media item
     * @param review    the review to add
     * @return the media
     */

    public Media addReview(String mediaName, Review review)  {
        MediaFunctions currentMedia = getCurrentMedia(mediaName);
        currentMedia.addReview(review);
        validateLibraryFunctions();
        return  currentMedia.getMedia();
    }

    /**
     * Returns a list of media items matching the specified type and category.
     *
     * @param type     the media type
     * @param category the media category
     * @return the list of matching Media objects
     */
    public ArrayList<Media> specificMediaCategory(MediaType type, MediaCategory category) {
        ArrayList<Media> mediaNames = new ArrayList<>();
        for (Media name : library.getMedia()) {
            if (name.getMediaType().equals(type) && name.getMediaCategory().equals(category)) {
                mediaNames.add(name);
            }
        }
        return mediaNames;
    }

    /**
     * Returns the media item with the specified name.
     *
     * @param mediaName the name of the media item
     * @return the Media object if found, otherwise null
     */
    private Media specificMedia(String mediaName) {
        ArrayList<Media> mediaList = library.getMedia();
        Media result = null;
        int i = 0;

        while (i < mediaList.size() && result == null) {
            Media name = mediaList.get(i);
            if (name.getName().equals(mediaName)) {
                result = name;
            }
            i++;
        }
        return result;
    }

    /**
     * Processes the return of a borrowed media item.
     *
     * @param mediaName the name of the media item
     * @return  the returned object[] of media and member
     * @throws MediaNotFound if the specified media cannot be found
     */

    public Object[] returnMedia(String mediaName) throws MediaNotFound {
        Media currentMedia = specificMedia(mediaName);
        if (currentMedia == null){
            throw  new MediaNotFound();
        }
        MediaFunctions functions = new MediaFunctions(currentMedia);
        member.removeBorrowedMedia(mediaName);
        functions.returnMedia();
        validateLibraryFunctions();
        return new Object[]{currentMedia,member};
    }

    /**
     * Retrieves a MediaFunctions instance for the specified media.
     *
     * @param mediaName the name of the media item
     * @return a MediaFunctions object wrapping the specified media
     */
    private MediaFunctions getMediaFunction(String mediaName) {
        return new MediaFunctions(specificMedia(mediaName));
    }

    /**
     * Allows a member to borrow a media item from the library system.
     * @param mediaName the name of the media item to borrow
     * @return an Object array containing:
     *           the updated Member object
     *          the borrowed Media object
     */

    public Object[] borrowMedia(String mediaName) {
        if (!offend()){
            member.addBorrowedMedia(mediaName);

        }
        MediaFunctions mediaFunction = getMediaFunction(mediaName);
                mediaFunction.borrowMedia();
        validateLibraryFunctions();
        return new Object[]{member,mediaFunction.getMedia()};
    }


    /**
     * Checks if a media item is currently available.
     *
     * @param mediaName the name of the media item
     * @return true if the media is available, false otherwise
     */
    public boolean isAvailable(String mediaName) {
        return getMediaFunction(mediaName).isAvailable();
    }

    /**
     * Checks if the waitlist for a media item is currently occupied.
     *
     * @param mediaName the name of the media item
     * @return true if the waitlist is occupied, false otherwise
     */
    public boolean isWaitlistOccupied(String mediaName) {
        return getMediaFunction(mediaName).isWaitlistOccupied();
    }

    /**
     * Checks if the member has committed any borrowing offenses.
     *
     * @return true if the member is flagged as an offender, false otherwise
     */
    public boolean offend() {
        return member.offender();
    }

    /**
     * Finds a resource by its name.
     *
     * @param name the name of the resource
     * @return the Resources object if found, otherwise null
     */
    private Resources findResources(String name) {
        ArrayList<Resources> mediaList = library.getResources();
        Resources result = null;
        int i = 0;

        while (i < mediaList.size() && result == null) {
            Resources resources = mediaList.get(i);
            if (resources.getName().equals(name)) {
                result = resources;
            }
            i++;
        }
        return result;

    }

    /**
     * Books a resource for the member within the specified time range.
     *
     * @param name  the name of the resource
     * @param start the start time of the booking
     * @param end   the end time of the booking
     */
    public Resources bookResources(String name, LocalDateTime start, LocalDateTime end) {
        Resources resources = findResources(name);
        if (resources != null){
            resources.addAppointment(new ResourceAppointment(member, start, end));

        }
        validateLibraryFunctions();
        return  resources;
    }

    /**
     * Converts a TimeAllocation object into a LocalDateTime start value.
     *
     * @param slot the selected time slot
     * @return the start time as LocalDateTime
     */

    public LocalDateTime getStartDate(TimeAllocation slot){
        return slot.date().atTime(slot.startTime());
    }

    /**
     * Converts a TimeAllocation object into a LocalDateTime end value.
     *
     * @param slot the selected time slot
     * @return the end time as LocalDateTime
     */

    public LocalDateTime getEndDate(TimeAllocation slot){
        return slot.date().atTime(slot.endTime());
    }


    /**
     * Adds the member to the waitlist for the specified media item.
     *
     * @param mediaName the name of the media item
     */
    public Media joinWaitList(String mediaName) {
        MediaFunctions currentMedia = getCurrentMedia(mediaName);

        currentMedia.joinWaitlist(member);
        validateLibraryFunctions();
        return currentMedia.getMedia();
    }

    /**
     * Returns a MediaFunctions instance for the specified media item.
     *
     * @param mediaName the name of the media item
     * @return the MediaFunctions object
     */
    private MediaFunctions getCurrentMedia(String mediaName) {
        return new MediaFunctions(specificMedia(mediaName));
    }

    /**
     * Returns the first member on the waitlist for the specified media item.
     *
     * @param mediaName the name of the media item
     * @return the MemberWaitlist object
     */
    public MemberWaitlist firstOnWaitlist(String mediaName) {
        return getCurrentMedia(mediaName).firstOnWaitlist();
    }

    /**
     * Removes and returns the first member on the waitlist for the specified media item.
     *
     * @param mediaName the name of the media item
     */
    public Media removeFirstOnWaitlist(String mediaName) {
        MediaFunctions currentMedia = getCurrentMedia(mediaName);
        currentMedia.removeFirstOnWaitlist();
        validateLibraryFunctions();

        return currentMedia.getMedia();

    }

    /**
     * Returns a list of resources.txt matching the specified type.
     *
     * @param type the resource type
     * @return the list of matching Resources objects
     */
    public ArrayList<Resources> showSpecificResource(ResourcesType type) {
        ArrayList<Resources> resources = new ArrayList<>();
        for (Resources resources1 : library.getResources()) {
            if (type.equals(resources1.getResourceType())) {
                resources.add(resources1);
            }
        }
        return resources;
    }

    /**
     * Filters out unavailable time slots for a resource from today's schedule.
     *
     * @param resources the resource to check
     * @return the list of available TimeSlot objects
     */
    public ArrayList<TimeAllocation> filterUnavailableTimeSlots(Resources resources) {
        return management.dailyTimeSlots(resources);
    }



    /**
     * Returns available time slots for the next 7 days for a resource.
     *
     * @param resources the resource to check
     * @return the list of available TimeSlot objects
     */
    public ArrayList<TimeAllocation> sevenDaysTimeSlots(Resources resources) {
        return management.getAvailableSlotsForNextWeek(resources);
    }

    /**
     * Returns the next X available time slots after 12:30 PM for a resource.
     *
     * @param resources the resource to check
     * @param value     the number of slots to return
     * @return the list of available TimeSlot objects
     */
    public ArrayList<TimeAllocation> specificRangeSlot(Resources resources, int value) {
        return management.getNextXAvailableAfter(LocalTime.of(12, 30), value,resources);
    }

    public  char[][] getMap(){
        return library.getMap().getGrid();
    }

    /**
     * Validates the integrity of the core library system components:
     * the library, member, time management, and all associated media and resources.
     *
     * @throws NullPointerException if any of the core components (library, member, management) are null
     * @throws IllegalStateException if any component fails its internal validation
     */

    private void validateLibraryFunctions() {
        Preconditions.checkNotNull(library, "Library must not be null.");
        Preconditions.checkNotNull(member, "Member must not be null.");
        Preconditions.checkNotNull(management, "TimeManagement must not be null.");

        Preconditions.checkNotNull(library, "Library cant be null");

    }

}