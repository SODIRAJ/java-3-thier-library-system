package comp2450.model;

import com.google.common.base.Preconditions;
import comp2450.exception.InvalidInputTypeException;
import comp2450.exception.InvalidNameException;

import java.util.ArrayList;

/**
 * Represents a library member with personal details and their interactions with library materials.
 * Tracks borrowed media.
 */
public class Member {

    private final String email;
    private final String firstName;
    private final String lastName;
    private final ArrayList<String> borrowedMedia;
    private static final int MAX_BORROWED_MEDIA = 2;

    /**
     * Constructs a Members object with basic personal information.
     * Initializes all collections and sets fault status to false.
     *
     * @param email     the member's email address
     * @param firstName the member's first name
     * @param lastName  the member's last name
     */
    public Member(String email, String firstName, String lastName) {
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.borrowedMedia = new ArrayList<>();
        validateMember();
    }

    public  static  class MemberBuilder{
        private String email;
        private String firstName;
        private String lastName;

        public MemberBuilder email(String email) throws InvalidNameException, InvalidInputTypeException {
            if (email.length() < 7 ){
                throw  new InvalidNameException();
            }
            if (!email.contains("@") || !email.contains(".")) {
                throw new InvalidInputTypeException();
            }
            this.email = email;
            return  this;
        }

        public MemberBuilder firstName(String firstName) throws InvalidNameException {
            if (firstName.length() < 2){
                throw  new InvalidNameException();
            }
            this.firstName = firstName;
            return  this;
        }

        public MemberBuilder lastName(String lastName) throws InvalidNameException {
            if (lastName.length() < 2){
                throw  new InvalidNameException();
            }
            this.lastName = lastName;
            return  this;
        }
        public Member build(){
            return  new Member(email,firstName,lastName);
        }
    }

    /**
     * Adds a borrowedMedia item to the member's borrowed list and validates the member.
     *
     * @param media the title of the borrowedMedia item
     */
    public void addBorrowedMedia(String media) {
        if (!offender()) {
            this.borrowedMedia.add(media);
        }
        validateMember();
    }

    /**
     * Returns the member's email address.
     *
     * @return the email address
     */
    public String getEmail() {
        return email;
    }

    /**
     * Returns the member's first name.
     *
     * @return the first name
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Returns the member's last name.
     *
     * @return the last name
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Returns the list of borrowedMedia items borrowed by the member.
     *
     * @return the list of borrowedMedia titles
     */
    public ArrayList<String> getBorrowedMedia() {
        return borrowedMedia;
    }

    /**
     * Removes a borrowedMedia item from the member's borrowed list.
     *
     * @param mediaItem the title of the borrowedMedia to remove
     */
    public void removeBorrowedMedia(String mediaItem) {
        borrowedMedia.remove(mediaItem);
    }

    /**
     * Flags the member as an offender if they have borrowed more than 2 borrowedMedia items.
     * @return true if the limit is exceeded, otherwise return false.
     */

    public boolean offender() {
        return borrowedMedia.size() >= MAX_BORROWED_MEDIA;
    }


    /**
     * Validates the member's personal and borrowed data.
     * Ensures all fields are non-null and meet minimum length requirements.
     */
    private void validateMember() {
        Preconditions.checkNotNull(email, "Email can't be null");
        Preconditions.checkNotNull(firstName, "First name can't be null");
        Preconditions.checkNotNull(lastName, "Last name can't be null");
        Preconditions.checkState(email.length() >= 7, "The length of the email needs to be at least seven(7)");
        Preconditions.checkState(firstName.length() > 1, "The length of the first name can't be less than 2");
        Preconditions.checkState(lastName.length() > 1, "The length of the last name can't be less than 2");

        for (String med : this.borrowedMedia) {
            Preconditions.checkNotNull(med, "Media can't be null");
            Preconditions.checkState(med.length() > 1, "The borrowedMedia name is too short.");
        }

    }
}