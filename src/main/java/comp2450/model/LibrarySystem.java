package comp2450.model;

import com.google.common.base.Preconditions;

import java.util.HashMap;
import java.util.Map;


/**
 * Represents the core system for managing library branches and registered members.
 * Provides functionality to add, retrieve, and remove members and libraries.
 */
public class LibrarySystem {

    // Stores members using their email as the unique key
   private HashMap<String, Member> members ;

    // Stores libraries using their name as the unique key
   private final HashMap<String, Library> library;

    /**
     * Initializes the LibrarySystem with empty member and library collections.
     */
    public LibrarySystem() {
        this.members = new HashMap<>();
        library = new HashMap<>();
        library.put("St Vital", new Library( "St Vital"));
        validateLibrarySystem();
    }

    /**
     * Adds a member to the system if the email is not already registered.
     *
     * @param member the member to add
     * @return true if the member was added successfully; false if the email already exists
     */
    public boolean addMember(Member member) {
        if (getMemberByEmail(member.getEmail()) != null) {
            return false; // Member already exists
        }
        members.put(member.getEmail(),member);
        validateLibrarySystem();
        return true;
    }

    /**
     * Sets the map of members for this class.
     *
     * @param members a HashMap where the key is a String identifier
     *                and the value is a Member object to associate
     *                with this instance
     */

    public void setMembers(HashMap<String, Member> members) {
        this.members = members;
    }

    /**
     * Retrieves a member by their email.
     *
     * @param email the email of the member to retrieve
     * @return the Member object if found; null otherwise
     */
    public Member getMemberByEmail(String email) {
       
        return members.get(email);
    }


    /**
     * Returns the map of all libraries in the system.
     *
     * @return the library map
     */
    public HashMap<String, Library> getLibrary() {
        validateLibrarySystem();
        return library;
    }

    /**
     * Retrieves a library by its name.
     *
     * @param libraryName the name of the library to retrieve
     * @return the Library object if found; null otherwise
     */
    public Library getLibraryByName(String libraryName) {
        validateLibrarySystem();
        return library.get(libraryName);
    }



    private void validateLibrarySystem() {
        Preconditions.checkNotNull(members, "Members map must not be null.");
        Preconditions.checkNotNull(library, "Library map must not be null.");


        for (Map.Entry<String, Library> entry : library.entrySet()) {
            Preconditions.checkNotNull(entry.getKey(), "Library name key must not be null.");
            Preconditions.checkNotNull(entry.getValue(), "Library object must not be null.");
            Preconditions.checkState(!entry.getKey().isBlank(), "Library name must not be blank.");
        }
    }


}
