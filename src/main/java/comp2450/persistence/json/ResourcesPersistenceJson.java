package comp2450.persistence.json;

import com.google.common.base.Preconditions;
import comp2450.exception.InvalidDateException;
import comp2450.exception.InvalidMemberException;
import comp2450.exception.InvalidNameException;
import comp2450.exception.InvalidNumberException;
import comp2450.model.*;

import javax.json.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;

/**
 * Handles persistence of {@link Resources} objects to and from a JSON file.
 * This class provides methods to save resources, load all resources,
 * and convert between JSON and domain objects. It ensures validation
 * of resources and appointments before persistence.
 */
public class ResourcesPersistenceJson {

    private final Path resourcesStorage;

    private final MemberPersistenceJson memberPersistence;

    /**
     * Constructs a new ResourcesPersistence instance.
     *
     * @param resourcesStorage   the file path where resources are stored
     * @param memberPersistence  persistence handler for members
     * @throws NullPointerException if resourcesStorage is null
     */
    public ResourcesPersistenceJson(Path resourcesStorage, MemberPersistenceJson memberPersistence) {
        Preconditions.checkNotNull(resourcesStorage, "Must pass a file reference!");
        this.resourcesStorage = resourcesStorage;
        this.memberPersistence = memberPersistence;
    }

    /**
     * Saves a single {@link Resources} object to persistent storage.
     * If the storage file already contains resources, they are loaded first,
     * then the new resource is added or updated, and all resources are saved back.
     *
     * @param resources the resource to save
     */
    public void saveResources(Resources resources) {
        checkResourcesPersistenceJson();

        HashMap<String, Resources> allResources = new HashMap<>();
        try {
            if (Files.size(resourcesStorage) != 0) {
                loadResources(allResources);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        allResources.put(resources.getName(), resources);
        saveResources(allResources.values());
    }

    /**
     * Loads all resources from persistent storage.
     *
     * @return a list of all validated resources
     */
    public ArrayList<Resources> loadAllResources() {
        checkResourcesPersistenceJson();
        ArrayList<Resources> resourcesList = new ArrayList<>();
        HashMap<String, Resources> resources = new HashMap<>();
        try {
            if (Files.size(resourcesStorage) != 0) {
                loadResources(resources);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        for (Resources res : resources.values()) {
            resourcesList.add(res);
        }
        return resourcesList;
    }

    /**
     * Loads resources from the JSON file into the provided map.
     *
     * @param resources map to populate with loaded resources
     */
    private void loadResources(HashMap<String, Resources> resources) {
        checkResourcesPersistenceJson();

        if (Files.exists(resourcesStorage)) {
            // only try to do this if the file even exists
            try {
                JsonReader reader = Json.createReader(Files.newInputStream(resourcesStorage));
                JsonObject resourcesJson = reader.readObject();
                for (String resourceName : resourcesJson.keySet()) {
                    JsonObject resourceJson = resourcesJson.getJsonObject(resourceName);

                    Resources res = new Resources.ResourcesBuilder()
                            .name(resourceJson.getString("name"))
                            .resourcesType(ResourcesType.valueOf(resourceJson.getString("type")))
                            .coordinate( resourceJson.getInt("xCoordinate"),
                                    resourceJson.getInt("yCoordinate"))
                            .build();


                    for (JsonValue appJson : resourceJson.getJsonArray("appointments")) {
                        res.addAppointment(appointmentsFromJson(appJson.asJsonObject()));
                    }
                    resources.put(res.getName(), res);
                }
            } catch (IOException | InvalidNameException | InvalidMemberException | InvalidDateException |
                     InvalidNumberException e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Converts a JSON object into a {@link ResourceAppointment}.
     *
     * @param appointmentJson JSON representation of an appointment
     * @return the constructed appointment
     * @throws InvalidMemberException if the member is invalid
     * @throws InvalidDateException   if the date is invalid
     */
    private ResourceAppointment appointmentsFromJson(JsonObject appointmentJson)
            throws InvalidMemberException, InvalidDateException {

        return new ResourceAppointment.ResourceAppointmentBuilder()
                .member(memberPersistence.loadMemberByEmail(appointmentJson.getString("email")))
                .startDate(LocalDateTime.parse(appointmentJson.getString("startTime")))
                .endDate(LocalDateTime.parse(appointmentJson.getString("endTime")))
                .build();
    }

    /**
     * Saves a collection of resources to persistent storage.
     *
     * @param resources the resources to save
     */
    private void saveResources(Collection<Resources> resources) {
        try {
            JsonWriter writer = Json.createWriter(Files.newOutputStream(resourcesStorage));
            JsonObjectBuilder resourcesJson = Json.createObjectBuilder();

            for (Resources res : resources) {
                JsonObjectBuilder singleResource = Json.createObjectBuilder()
                        .add("name", res.getName())
                        .add("type", res.getResourceType().toString())
                        .add("xCoordinate", res.getCoordinate().x())
                        .add("yCoordinate", res.getCoordinate().y());

                singleResource.add("appointments", appointmentToJson(res.getAppointments()));
                resourcesJson.add(res.getName(), singleResource.build());
            }

            writer.writeObject(resourcesJson.build());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Ensures the resources storage path is not null.
     */
    private void checkResourcesPersistenceJson() {
        Preconditions.checkNotNull(resourcesStorage);
    }

    /**
     * Converts a list of appointments into a JSON array.
     *
     * @param appointments list of appointments to convert
     * @return JSON array representation of appointments
     */
    private JsonArray appointmentToJson(ArrayList<ResourceAppointment> appointments) {
        JsonArrayBuilder resourcesBuilder = Json.createArrayBuilder();
        for (ResourceAppointment appointment : appointments) {
            appointment.validateAppointments();
            JsonObject singleResource = Json.createObjectBuilder()
                    .add("email", appointment.getMember().getEmail())
                    .add("startTime", appointment.getStartTime().toString())
                    .add("endTime", appointment.getEndTime().toString())
                    .build();
            resourcesBuilder.add(singleResource);
        }
        return resourcesBuilder.build();
    }
}