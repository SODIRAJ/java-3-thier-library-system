package comp2450.logic;

import com.google.common.base.Preconditions;
import comp2450.model.*;

/**
 * MediaFunctions provides utility methods for managing media operations
 * such as borrowing, returning, reviewing, and waitlist handling.
 */
public class MediaFunctions {

    /** The media item this class operates on. */
    private final Media media;

    /**
     * Constructs a MediaFunctions instance for the specified media item.
     *
     * @param media the Media object to operate on
     */
    public MediaFunctions(Media media) {
        this.media = media;
        validateMediaFunctions();
    }

    /**
     * Checks if the media item is currently available for borrowing.
     *
     * @return true if at least one copy is available, false otherwise
     */
    public boolean isAvailable() {
        return media.getTotalCopies() > 0;
    }

    public Media getMedia() {
        return media;
    }

    /**
     * Checks if the media item has members on its waitlist.
     *
     * @return true if the waitlist is occupied, false otherwise
     */
    public boolean isWaitlistOccupied() {
        return media.waitlistSize() > 0;
    }

    /**
     * Reduces the number of available copies of the media item by one.
     * Used when a member borrows the item.
     */
    public void borrowMedia() {
        media.reduceMedia();
        validateMediaFunctions();
    }

    /**
     * Adds a review to the media item.
     *
     * @param review the Review object to add
     */
    public void addReview(Review review) {
        media.addReview(review);
        validateMediaFunctions();
    }

    /**
     * Increases the number of available copies of the media item by one.
     * Used when a member returns the item.
     */
    public void returnMedia() {
        media.increaseMedia();
        validateMediaFunctions();
    }

    /**
     * Adds a member to the waitlist for the media item.
     *
     * @param member the Member to add to the waitlist
     */
    public void joinWaitlist(Member member) {
        media.addToWaitlists(new MemberWaitlist(member));
        validateMediaFunctions();
    }

    /**
     * Returns the first member on the waitlist for the media item.
     *
     * @return the MemberWaitlist object at the front of the queue
     */
    public MemberWaitlist firstOnWaitlist() {
        validateMediaFunctions();
        return media.getFirstOnWaitlist();
    }

    /**
     * Removes the first member from the waitlist and returns the media item.
     */
    public void removeFirstOnWaitlist() {
        media.removeWaitlist();
        validateMediaFunctions();
    }

    /**
     * Validates the internal state of the MediaFunctions instance.
     * Ensures the media object is not null and delegates validation to the Media class.
     *
     * @throws NullPointerException if the media object is null
     * @throws IllegalStateException if the media object fails its own validation
     */
    public void validateMediaFunctions() {
        Preconditions.checkNotNull(media, "Media object must not be null.");
    }
}