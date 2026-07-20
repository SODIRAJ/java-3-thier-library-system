package comp2450;

import comp2450.UI.CommonOutput;
import comp2450.UI.EnumStorage;
import comp2450.UI.LibraryInterface;
import comp2450.logic.LibrarySystemLogic;
import comp2450.logic.UserInputValidation;
import comp2450.persistence.json.MediaPersistenceJson;
import comp2450.persistence.json.MemberPersistenceJson;
import comp2450.persistence.json.ResourcesPersistenceJson;

import java.nio.file.Path;
import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        Scanner s = new Scanner(System.in);

        MemberPersistenceJson memberPersistence = new MemberPersistenceJson(Path.of("member.json"));
        MediaPersistenceJson mediaPersistence = new MediaPersistenceJson(Path.of("media.json"),memberPersistence);
        ResourcesPersistenceJson resourcesPersistence = new ResourcesPersistenceJson(Path.of("resources.json"),memberPersistence);
        CommonOutput output = new CommonOutput();
        LibrarySystemLogic logic = new LibrarySystemLogic();
        EnumStorage storage = new EnumStorage();
        UserInputValidation validation = new UserInputValidation();

        // initializing my interface
        LibraryInterface libraryInterface = new LibraryInterface(output,validation,logic,storage,
                mediaPersistence, memberPersistence,resourcesPersistence,s);
        libraryInterface.startingTask();

    }
}