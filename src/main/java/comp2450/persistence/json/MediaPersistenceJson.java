package comp2450.persistence.json;

import com.google.common.base.Preconditions;
import comp2450.exception.InvalidMemberException;
import comp2450.exception.InvalidNameException;
import comp2450.exception.InvalidNumberException;
import comp2450.model.*;

import javax.json.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Handles persistence of {@link Media} objects to and from a JSON file.
 * Provides methods to save media, load all media, and convert between
 * JSON and domain objects. Ensures validation of media, reviews, and
 * waitlists before persistence.
 */
public class MediaPersistenceJson {

    private final Path mediaStorage;

    private final MemberPersistenceJson memberPersistence;

    /**
     * Constructs a new MediaPersistence instance.
     *
     * @param mediaStorage       the file path where media are stored
     * @param memberPersistence  persistence handler for members
     */
    public MediaPersistenceJson(Path mediaStorage, MemberPersistenceJson memberPersistence) {
        this.mediaStorage = mediaStorage;
        this.memberPersistence = memberPersistence;
    }

    /**
     * Saves a single {@link Media} object to persistent storage.
     * If the storage file already contains media, they are loaded first,
     * then the new media is added or updated, and all media are saved back.
     *
     * @param media the media to save
     */
    public void saveMedia(Media media) {
        checkMediaPersistenceJson();

        HashMap<String, Media> allMedias = new HashMap<>();
        try {
            if (Files.size(mediaStorage) != 0) {
                loadMedias(allMedias);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        allMedias.put(media.getName(), media);
        saveMedias(allMedias.values());
    }

    /**
     * Loads all media from persistent storage.
     *
     * @return a list of all validated media
     */
    public ArrayList<Media> loadAllMedia() {
        ArrayList<Media> mediaList = new ArrayList<>();
        HashMap<String, Media> mediaHashMap = new HashMap<>();

        try {
            if (Files.size(mediaStorage) != 0) {
                loadMedias(mediaHashMap);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        for (Media media : mediaHashMap.values()) {
            mediaList.add(media);
        }

        return mediaList;
    }

    /**
     * Loads media from the JSON file into the provided map.
     *
     * @param mediaCollection map to populate with loaded media
     */
    private void loadMedias(HashMap<String, Media> mediaCollection) {
        checkMediaPersistenceJson();

        if (Files.exists(mediaStorage)) {
            try {
                JsonReader reader = Json.createReader(Files.newInputStream(mediaStorage));
                JsonObject mediasJson = reader.readObject();
                for (String mediaName : mediasJson.keySet()) {
                    JsonObject mediaJson = mediasJson.getJsonObject(mediaName);
                    Media media = new Media.MediaBuilder()
                            .name(mediaJson.getString("name"))
                            .totalCopies(mediaJson.getInt("copiesAvailable"))
                            .mediaCategory(MediaCategory.valueOf(mediaJson.getString("category")))
                            .mediaType(MediaType.valueOf(mediaJson.getString("type")))
                            .coordinate(mediaJson.getInt("xCoordinate"),
                                    mediaJson.getInt("yCoordinate"))
                            .build();

                    for (JsonValue reviewJson : mediaJson.getJsonArray("reviews")) {
                        media.addReview(reviewFromJson(reviewJson.asJsonObject()));
                    }

                    for (JsonValue waitlistJson : mediaJson.getJsonArray("waitlist")) {
                        media.addToWaitlists(waitListFromJson(waitlistJson.asJsonObject()));
                    }
                    mediaCollection.put(media.getName(), media);
                }

            } catch (IOException | InvalidNameException | InvalidNumberException | InvalidMemberException e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Saves a collection of media to persistent storage.
     *
     * @param mediaCollection the media to save
     */
    private void saveMedias(Collection<Media> mediaCollection) {
        try {
            JsonWriter writer = Json.createWriter(Files.newOutputStream(mediaStorage));
            JsonObjectBuilder mediasJson = Json.createObjectBuilder();

            for (Media media : mediaCollection) {
                JsonObjectBuilder mediaJsonBuilder = Json.createObjectBuilder()
                        .add("name", media.getName())
                        .add("type", media.getMediaType().toString())
                        .add("category", media.getMediaCategory().toString())
                        .add("copiesAvailable", media.getTotalCopies())
                        .add("xCoordinate", media.getCoordinate().x())
                        .add("yCoordinate", media.getCoordinate().y());

                mediaJsonBuilder.add("reviews", reviewToJson(media.getReview()));
                mediaJsonBuilder.add("waitlist", waitListToJson(media.getWaitlists()));

                mediasJson.add(media.getName(), mediaJsonBuilder.build());
            }

            writer.writeObject(mediasJson.build());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Converts a JSON object into a {@link Review}.
     *
     * @param reviewJson JSON representation of a review
     * @return the constructed review
     */
    private Review reviewFromJson(JsonObject reviewJson) {
        return new Review(reviewJson.getString("info"),
                reviewJson.getString("item"),
                memberPersistence.loadMemberByEmail(reviewJson.getString("email"))
        );
    }

    /**
     * Converts a JSON object into a {@link MemberWaitlist}.
     *
     * @param waitlistJson JSON representation of a waitlist entry
     * @return the constructed waitlist entry
     * @throws InvalidMemberException if the member is invalid
     */
    private MemberWaitlist waitListFromJson(JsonObject waitlistJson) throws InvalidMemberException {
        Member member = memberPersistence.loadMemberByEmail(waitlistJson.getString("email"));
        MemberWaitlist waitlist = new MemberWaitlist.MemberWaitlistBuilder()
                .member(member).build();
        waitlist.setPosition(waitlistJson.getInt("position"));
        return waitlist;
    }

    /**
     * Converts a list of reviews into a JSON array.
     *
     * @param reviewList list of reviews to convert
     * @return JSON array representation of reviews
     */
    private JsonArray reviewToJson(ArrayList<Review> reviewList) {
        JsonArrayBuilder reviewsBuilder = Json.createArrayBuilder();
        for (Review review : reviewList) {
            JsonObject reviewObj = Json.createObjectBuilder()
                    .add("email", review.member().getEmail())
                    .add("info", review.reviewInfo())
                    .add("item", review.materialReviewed())
                    .build();
            reviewsBuilder.add(reviewObj);
        }
        return reviewsBuilder.build();
    }

    /**
     * Converts a waitlist queue into a JSON array.
     *
     * @param waitlistList queue of waitlist entries
     * @return JSON array representation of waitlist entries
     */
    private JsonArray waitListToJson(Queue<MemberWaitlist> waitlistList) {
        JsonArrayBuilder waitlistsBuilder = Json.createArrayBuilder();
        for (MemberWaitlist memberWaitlist : waitlistList) {
            JsonObject waitlistJson = Json.createObjectBuilder()
                    .add("email", memberWaitlist.getMember().getEmail())
                    .add("position", memberWaitlist.getPosition())
                    .build();
            waitlistsBuilder.add(waitlistJson);
        }
        return waitlistsBuilder.build();
    }

    /**
     * Ensures the media storage path is not null.
     */
    private void checkMediaPersistenceJson() {
        Preconditions.checkNotNull(mediaStorage);
    }
}
