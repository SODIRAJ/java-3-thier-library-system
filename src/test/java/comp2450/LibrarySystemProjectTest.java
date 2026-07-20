package comp2450;

import comp2450.logic.LibraryBuilder;
import comp2450.logic.TestResults;
import comp2450.model.*;
import java.util.ArrayList;

import static comp2450.UI.OutputTools.green;
import static comp2450.UI.OutputTools.red;

public class LibrarySystemProjectTest {


    public static void main(String[] args) {
        int success =0;
        int failures =0;


        TestResults testResults = StackTest.runTest();
        System.out.println("\n\n Logic and Domain layer test data");

        ArrayList<Media> media = LibraryBuilder.loadMediaFromFileTest();
        ArrayList<Resources> resources = LibraryBuilder.loadResourcesFromFileTest();

        TestResults logicResults = new MemberTest().runTest(media,resources);
        TestResults resourcesResults = new ResourcesTest().runTest();
        TestResults mediaResults = new MediaTest().runTest();


        success += logicResults.successes() + resourcesResults.successes()+ mediaResults.successes() + testResults.successes();
        failures += logicResults.failures() + resourcesResults.failures() + mediaResults.failures() + testResults.failures();
        System.out.printf("Total tests: %d\n", (success+ failures));
        System.out.printf("\tSuccesses: %d\n", success);
        System.out.printf("\tFailures: %d\n", failures);

        if (failures> 0) {
            red("There were test failures.");
        } else {
            green("All tests passed!");
        }


    }
}
