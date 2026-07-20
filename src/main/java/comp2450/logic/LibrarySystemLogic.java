package comp2450.logic;

import com.google.common.base.Preconditions;
import comp2450.model.Library;
import comp2450.model.LibrarySystem;
import comp2450.model.Member;

import java.util.HashMap;

/**
 * LibrarySystemLogic acts as a wrapper around LibrarySystem,
 * providing simplified access to core operations like member management and library retrieval.
 */
public class LibrarySystemLogic {

    private final LibrarySystem librarySystem;

    /**
     * Constructs a new LibrarySystemLogic instance.
     * Initializes the internal LibrarySystem.
     */
    public LibrarySystemLogic() {
        librarySystem = new LibrarySystem();
        validateLibrarySystemLogic();
    }

    /**
     * Returns the LibrarySystem instance associated with this class.
     *
     * @return the current LibrarySystem object
     */

    public LibrarySystem getLibrarySystem() {
        return librarySystem;
    }

    /**
     * Adds a new member to the library system.
     *
     * @param member the Member object to add
     * @return true if the member was successfully added, false otherwise
     */
    public boolean addMember(Member member) {
        validateLibrarySystemLogic();
        return librarySystem.addMember(member);
    }

    /**
     * Retrieves a member from the system using their email address.
     *
     * @param email the email address of the member
     * @return the Member object if found, otherwise null
     */
    public Member getMember(String email) {
        validateLibrarySystemLogic();
        return librarySystem.getMemberByEmail(email);
    }

    /**
     * Returns a map of all available libraries in the system.
     *
     * @return a HashMap of library names to Library objects
     */
    public HashMap<String, Library> showAvailableLibraries() {
        validateLibrarySystemLogic();
        return librarySystem.getLibrary();
    }

    /**
     * Retrieves a specific library by its name.
     *
     * @param name the name of the library
     * @return the Library object if found, otherwise null
     */
    public Library library(String name) {
        validateLibrarySystemLogic();
        return librarySystem.getLibraryByName(name);
    }

    /**
     * Validates the internal state of the library system.
     * Ensures the librarySystem object is not null and delegates validation to its own logic.
     *
     * @throws NullPointerException if the librarySystem is null
     * @throws IllegalStateException if the librarySystem fails its own validation
     */

    private void validateLibrarySystemLogic() {
        Preconditions.checkNotNull(librarySystem, "LibrarySystem must not be null.");

    }

}
