package comp2450.model;

import com.google.common.base.Preconditions;
import comp2450.exception.InvalidNameException;
import comp2450.exception.InvalidNumberException;

import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Represents a resource that can be booked by members.
 * Each resource has a name, a type, and a list of scheduled appointments.
 */
public class Resources {

    private final String name;
    private final ResourcesType resourceType;
    private final Coordinate coordinate;

    // List of all appointments booked for this resource
    private final ArrayList<ResourceAppointment> appointments;

    /**
     * Constructs a Resources object with a name and type.
     * Initializes the appointment list and validates the resource state.
     *
     * @param name          the name of the resource
     * @param resourceType  the type/category of the resource
     */
    public Resources(String name, ResourcesType resourceType, Coordinate coordinate) {
        this.name = name;
        this.resourceType = resourceType;
        appointments = new ArrayList<>();
        this.coordinate = coordinate;
        validateResources(); // Ensure resource is properly initialized
    }

    public  static  class ResourcesBuilder{
        private String name;
        private ResourcesType resourceType;
        private Coordinate coordinate;

        public ResourcesBuilder() {
        }

        public ResourcesBuilder name(String name) throws InvalidNameException {
            if (name.length() < 2){
                throw  new InvalidNameException();
            }
            this.name = name;
            return  this;
        }

        public ResourcesBuilder coordinate(int x,int y) throws InvalidNumberException {
            if (x<0 || y<0 || (x==0&&y==0)){
                throw  new InvalidNumberException();
            }
            this.coordinate = new Coordinate(x,y);
            return  this;
        }

        public ResourcesBuilder resourcesType(ResourcesType resourceType) {
            Preconditions.checkNotNull(resourceType, "mediaType should not be null.");
            this.resourceType = resourceType;
            return  this;
        }

        public  Resources build(){
            return new Resources(name,resourceType,coordinate);
        }
    }

    public Coordinate getCoordinate() {
        validateResources();
        return coordinate;
    }


    /**
     * Returns the name of the resource.
     * Performs validation before returning.
     *
     * @return the resource name
     */
    public String getName() {
        validateResources();
        return name;
    }

    /**
     * Adds a new appointment to the resource's schedule.
     *
     * @param appointment the appointment to be added
     */
    public void addAppointment(ResourceAppointment appointment) {
        appointments.add(appointment);
    }

    public ArrayList<ResourceAppointment> getAppointments() {
        return appointments;
    }

    /**
     * Returns the type/category of the resource.
     *
     * @return the resource type
     */
    public ResourcesType getResourceType() {
        return resourceType;
    }


    /**
     * Checks whether the resource is available for a given time range.
     * Returns false if it does not exist .
     *
     * @param endTime   the proposed end time
     * @param startTime the proposed start time
     * @return true if the date already exist, false if it does not
     */
    public boolean isAvailableDate(LocalDateTime startTime, LocalDateTime endTime) {
        for (ResourceAppointment existing : appointments) {
            LocalDateTime existingStart = existing.getStartTime();
            LocalDateTime existingEnd = existing.getEndTime();

            boolean overlap = !(
                    endTime.isEqual(existingStart) || endTime.isBefore(existingStart) ||
                            startTime.isEqual(existingEnd) || startTime.isAfter(existingEnd)
            );

            if (overlap) {
                return true;
            }
        }
        return false;




    }

    /**
     * Validates the internal state of the resource.
     * Ensures the name and type are not null and that the name is sufficiently descriptive.
     * Also validates all associated appointments.
     */
    private void validateResources() {
        Preconditions.checkNotNull(name, "Resource name can't be null");
        Preconditions.checkState(name.length() > 1, "The length of the resource name can't be less than 2");
        Preconditions.checkNotNull(resourceType, "Resource type cannot be null");
        Preconditions.checkNotNull(coordinate, "Coordinate  cannot be null");
        for (ResourceAppointment appointment : appointments) {
            appointment.validateAppointments(); // Ensure each appointment is valid
        }
    }
}