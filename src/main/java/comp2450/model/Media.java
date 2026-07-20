package comp2450.model;

import com.google.common.base.Preconditions;
import comp2450.exception.InvalidNameException;
import comp2450.exception.InvalidNumberException;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Queue;


/**
 * Represents a media item in the library system.
 * Each media has a name, type, category, available copies, reviews, and a waitlist of members.
 */
public class Media {

    private final String name;
    private final MediaType mediaType;
    private int totalCopies;
    private final MediaCategory mediaCategory;
    private final ArrayList<Review> review;
    private final Queue<MemberWaitlist> waitlists;
    private final Coordinate coordinate;

    /**
     * Constructs a Media object with the specified name, type, quantity, and category.
     * Initializes the review list and waitlist queue, then validates the media state.
     *
     * @param name       the name of the media item
     * @param mediaType  the type of media
     * @param totalMedia the initial number of available copies
     * @param category   the category of the media
     * @param coordinate the location of the media on library map
     */
    public Media(String name, MediaType mediaType, int totalMedia, MediaCategory category, Coordinate coordinate) {
        this.name = name;
        this.totalCopies = totalMedia;
        this.mediaType = mediaType;
        this.mediaCategory = category;
        this.review = new ArrayList<>();
        this.waitlists = new ArrayDeque<>();
        this.coordinate = coordinate;
        validateMedia(); // Validate initial state
    }

    public  static class MediaBuilder{
        private  String name;
        private  MediaType mediaType;
        private int totalCopies;
        private  MediaCategory mediaCategory;
        private Coordinate coordinate;

        public MediaBuilder() {
        }

        public MediaBuilder name(String name) throws InvalidNameException {
            if (name.length() < 2){
                throw  new InvalidNameException();
            }
            this.name = name;
            return  this;
        }

        public MediaBuilder coordinate(int x, int y) throws InvalidNumberException {
            if (x<0 || y<0 || (x==0&&y==0)){
                throw  new InvalidNumberException();
            }
            this.coordinate = new Coordinate(x,y);
            return  this;
        }

        public MediaBuilder mediaType(MediaType mediaType) {
            Preconditions.checkNotNull(mediaType, "mediaType should not be null.");
            this.mediaType = mediaType;
            return  this;
        }

        public MediaBuilder mediaCategory(MediaCategory mediaCategory) throws InvalidNameException{
            Preconditions.checkNotNull(mediaCategory, "mediaCategory should not be null.");
            this.mediaCategory = mediaCategory;
            return  this;
        }

        public MediaBuilder totalCopies(int totalCopies) throws InvalidNumberException {
            if (totalCopies < 0){
                throw  new InvalidNumberException();
            }
            this.totalCopies = totalCopies;
            return  this;
        }

        public  Media build(){
            return  new Media(name,mediaType,totalCopies,mediaCategory,coordinate);
        }
    }

    public Coordinate getCoordinate() {
      validateMedia();
        return coordinate;
    }

    public Queue<MemberWaitlist> getWaitlists() {
        return waitlists;
    }

    /**
     * Returns the number of members currently on the waitlist.
     *
     * @return the size of the waitlist
     */
    public int waitlistSize() {
        return waitlists.size();
    }

    /**
     * Returns the first member in the waitlist queue.
     * Validates the media before returning.
     *
     * @return the first member on the waitlist
     */
    public MemberWaitlist getFirstOnWaitlist() {
        validateMedia();
        return waitlists.peek();
    }

    /**
     * Returns the list of reviews for this media.
     * Validates the media before returning.
     *
     * @return the list of reviews
     */
    public ArrayList<Review> getReview() {
        validateMedia();
        return review;
    }

    /**
     * Adds a new review to the media.
     * Validates the media after the addition.
     *
     * @param review the review to add
     */
    public void addReview(Review review) {
        this.review.add(review);
        validateMedia();
    }

    /**
     * Updates the position of each member in the waitlist.
     * Assigns sequential positions starting from 1.
     */
    private void setWaitlistPosition() {
        int position = 1;
        for (MemberWaitlist member : waitlists) {
            member.setPosition(position);
            position++;
        }
        //validateMedia();
    }

    /**
     * Returns the type of this media.
     *
     * @return the media type
     */
    public MediaType getMediaType() {
        return mediaType;
    }

    /**
     * Returns the category of this media.
     *
     * @return the media category
     */
    public MediaCategory getMediaCategory() {
        return mediaCategory;
    }

    /**
     * Adds a member to the waitlist queue.
     * Updates waitlist positions and validates the media state.
     *
     * @param waitlists the member to add to the waitlist
     */
    public void addToWaitlists(MemberWaitlist waitlists) {
        this.waitlists.add(waitlists);
        setWaitlistPosition();
        validateMedia();
    }

    /**
     * Removes the first member from the waitlist queue.
     * Updates waitlist positions and validates the media state.
     */
    public void removeWaitlist() {
        validateMedia();
        waitlists.remove();
        setWaitlistPosition();
        validateMedia();
    }

    /**
     * Returns the name of the media item.
     *
     * @return the media name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the total number of available copies.
     * Validates the media before returning.
     *
     * @return the number of available copies
     */
    public int getTotalCopies() {
        validateMedia();
        return totalCopies;
    }

    /**
     * Reduces the available media count by one.
     * Validates the media before and after the operation.
     */
    public void reduceMedia() {
        validateMedia();
        this.totalCopies--;
        validateMedia();
    }

    /**
     * Increases the available media count by one.
     * Validates the media before and after the operation.
     */
    public void increaseMedia() {
        validateMedia();
        this.totalCopies++;
        validateMedia();
    }



    /**
     * Validates the internal state of the media.
     * Ensures name, type, category, and quantity are valid.
     * Also validates each member in the waitlist and each review.
     */
    private void validateMedia() {
        Preconditions.checkNotNull(this.name, "Media name should not be null");
        Preconditions.checkState(this.name.length() > 1, "The media name is too short.");
        Preconditions.checkState(totalCopies >= 0, "This media is not available.");
        Preconditions.checkNotNull(this.mediaType, "MediaType should not be null");
        Preconditions.checkState(this.mediaType.toString().length() > 1, "The mediaType is too short.");
        Preconditions.checkNotNull(this.mediaCategory, "MediaCategory should not be null");
        Preconditions.checkState(this.mediaCategory.toString().length() > 1, "The mediaCategory is too short.");
        for (MemberWaitlist wait : waitlists) {
            Preconditions.checkNotNull(wait, "Waitlist should not be null");
        }
        Preconditions.checkNotNull(coordinate, "Coordinate  cannot be null");

        for (Review review1 : review) {
            Preconditions.checkNotNull(review1, "Review  cannot be null"); // Validate each review
        }
    }
}