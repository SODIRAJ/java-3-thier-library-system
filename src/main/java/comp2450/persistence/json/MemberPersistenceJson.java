package comp2450.persistence.json;

import com.google.common.base.Preconditions;
import comp2450.exception.InvalidInputTypeException;
import comp2450.exception.InvalidNameException;
import comp2450.model.Member;

import javax.json.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;

/**
 * Handles persistence of {@link Member} objects to and from a JSON file.
 * Provides methods to save members, load members by email, and convert
 * between JSON and domain objects. Ensures validation of members before
 * persistence.
 */
public class MemberPersistenceJson {

    private final Path memberStorage;

    /**
     * Constructs a new MemberPersistence instance.
     *
     * @param memberStorage the file path where members are stored
     */
    public MemberPersistenceJson(Path memberStorage) {
        this.memberStorage = memberStorage;
    }

    /**
     * Saves a single {@link Member} object to persistent storage.
     * If the storage file already contains members, they are loaded first,
     * then the new member is added or updated, and all members are saved back.
     *
     * @param member the member to save
     */
    public void saveMember(Member member) {
        checkMemberPersistenceJson();

        HashMap<String, Member> allMembers = new HashMap<>();
        try {
            if (Files.size(memberStorage) != 0) {
                loadMembers(allMembers);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        allMembers.put(member.getEmail(), member);
        saveMembers(allMembers.values());
    }

    /**
     * Loads all Members from persistent storage.
     *
     * @return a map of all validated members
     */
    public HashMap<String,Member> loadAllMember() {
        HashMap<String,Member> memberList = new HashMap<>();

        try {
            if (Files.size(memberStorage) != 0) {
                loadMembers(memberList);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return memberList;
    }

    /**
     * Saves a collection of members to persistent storage.
     *
     * @param members the members to save
     */
    private void saveMembers(Collection<Member> members) {
        try {
            JsonWriter writer = Json.createWriter(Files.newOutputStream(memberStorage));
            JsonObjectBuilder membersJson = Json.createObjectBuilder();

            for (Member member : members) {
                JsonObjectBuilder memberJsonBuilder = Json.createObjectBuilder()
                        .add("email", member.getEmail())
                        .add("firstName", member.getFirstName())
                        .add("lastName", member.getLastName());
                memberJsonBuilder.add("borrowedMedia", borrowedMediaToJson(member.getBorrowedMedia()));
                membersJson.add(member.getEmail(), memberJsonBuilder.build());
            }

            writer.writeObject(membersJson.build());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Loads a member by their email address from persistent storage.
     *
     * @param email the email of the member to load
     * @return the member with the given email, or {@code null} if not found
     * @throws NullPointerException if email is null
     */
    public Member loadMemberByEmail(String email) {
        Preconditions.checkNotNull(email);
        checkMemberPersistenceJson();
        HashMap<String, Member> member = new HashMap<>();
        try {
            if (Files.size(memberStorage) != 0) {
                loadMembers(member);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return member.get(email);
    }

    /**
     * Loads all members from the JSON file into the provided map.
     *
     * @param members map to populate with loaded members
     * @throws RuntimeException if an error occurs during loading
     */
    private void loadMembers(HashMap<String, Member> members) throws RuntimeException {
        checkMemberPersistenceJson();

        if (Files.exists(memberStorage)) {
            try {
                JsonReader reader = Json.createReader(Files.newInputStream(memberStorage));
                JsonObject membersJson = reader.readObject();
                for (String trainerName : membersJson.keySet()) {
                    JsonObject memberJson = membersJson.getJsonObject(trainerName);
                    Member member = new Member.MemberBuilder()
                            .email(memberJson.getString("email"))
                            .lastName(memberJson.getString("lastName"))
                            .firstName(memberJson.getString("firstName"))
                            .build();

                    for (JsonValue borrowedMediaJson : memberJson.getJsonArray("borrowedMedia")) {
                        member.addBorrowedMedia(((JsonString) borrowedMediaJson).getString());
                    }
                    members.put(member.getEmail(), member);
                }
            } catch (IOException | InvalidNameException | InvalidInputTypeException e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Converts a list of borrowed media items into a JSON array.
     *
     * @param borrow list of borrowed media strings
     * @return JSON array representation of borrowed media
     */
    private JsonArray borrowedMediaToJson(ArrayList<String> borrow) {
        JsonArrayBuilder builder = Json.createArrayBuilder();
        for (String borrowedMedia : borrow) {
            builder.add(borrowedMedia);
        }
        return builder.build();
    }

    /**
     * Ensures the member storage path is not null.
     */
    private void checkMemberPersistenceJson() {
        Preconditions.checkNotNull(memberStorage);
    }
}