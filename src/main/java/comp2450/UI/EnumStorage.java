package comp2450.UI;

import comp2450.model.MediaCategory;
import comp2450.model.MediaType;
import comp2450.model.ResourcesType;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * EnumStorage provides utility methods to retrieve all enum constants
 * from MediaCategory, MediaType, and ResourcesType as ArrayLists.
 */
public class EnumStorage {

    /**
     * Returns the list of all MediaCategory enum values.
     *
     * @return the list of MediaCategory values
     */
    public ArrayList<MediaCategory> mediaCategories() {
        return new ArrayList<>(Arrays.asList(MediaCategory.values()));
    }

    /**
     * Returns the list of all MediaType enum values.
     *
     * @return the list of MediaType values
     */
    public ArrayList<MediaType> mediaTypes() {
        return new ArrayList<>(Arrays.asList(MediaType.values()));
    }

    /**
     * Returns the list of all ResourcesType enum values.
     *
     * @return the list of ResourcesType values
     */
    public ArrayList<ResourcesType> resourcesType() {
        return new ArrayList<>(Arrays.asList(ResourcesType.values()));
    }
}
