package comp2450.model;

import com.google.common.base.Preconditions;
import comp2450.logic.LibraryBuilder;

import java.util.ArrayList;

/**
 * Represents a Library with a name and collections of media, resources.txt, and a map layout.
 */
public class Library {

    private final String libraryName;
    private  ArrayList<Media> media;
    private  ArrayList<Resources> resources;
    private final LibraryMap map;

    /**
     * Constructs a Library with the given name.
     * Initializes media, resources.txt, and map collections.
     *
     * @param libraryName the name of the library
     */
    public Library(String libraryName) {
        this.libraryName = libraryName;
        this.resources = new ArrayList<>();
        this.media = new ArrayList<>();
        map = LibraryBuilder.buildDefaultMap();
        validateLibrary();
    }

    /**
     * Returns the list of media items available in the library.
     *
     * @return the list of Media objects
     */
    public ArrayList<Media> getMedia() {
        return media;
    }

    /**
     * Returns the list of resources.txt available in the library.
     *
     * @return the list of Resources objects
     */
    public ArrayList<Resources> getResources() {
        return resources;
    }

    /**
     * Sets the list of media objects for this class.
     *
     * @param media an ArrayList containing Media objects to associate with this instance
     */

    public void setMedia(ArrayList<Media> media) {
        this.media = media;
    }

    /**
     * Sets the list of resource objects for this class.
     *
     * @param resources an ArrayList containing Resources objects to associate with this instance
     */

    public void setResources(ArrayList<Resources> resources) {
        this.resources = resources;
    }

    /**
     * Validates the state of the library and its contents.
     * Ensures the library name is not null and has sufficient length.
     * Also validates all media and resource items.
     */
    private void validateLibrary() {
        Preconditions.checkState(libraryName.length() > 4,
                "The length of characters in library name must be > 4");
        Preconditions.checkNotNull(libraryName, "Library name cannot be null.");

    }

    public LibraryMap getMap() {
        return map;
    }
}