package comp2450.model;

import comp2450.logic.TestResults;
import comp2450.logic.ValidationTest;

import java.util.ArrayList;

/**
 * Runs tests for creating and validating reviews.
 */
public class ReviewTest {

    private int success;
    private int failures;

    /**
     * Executes review creation tests for a given member and material.
     * Includes both happy path and edge case scenarios.
     * @param member The member creating the review
     * @param materialReviewed The material being reviewed
     * @return A list of Review objects created during the tests
     */
    public ArrayList<Review> runTests(Member member, String materialReviewed) {
        ValidationTest test = new ValidationTest();
        ArrayList<Review> reviews = new ArrayList<>();

        // happy path
        String reviewInfo1 = test.testName("ok", "review data successfully created");
        String reviewInfo2 = test.testName("very impressed with the write up", "review data successfully created");
        String reviewInfo3 = test.testName("oh my days what a story you are gonna love just give it a shot",
                "review data successfully created");

        // edge cases
        String badReviewInfo1 = test.testName("", "Review info can't be empty");
        String badReviewInfo2 = test.testName("  ", "Review info can't be blank spaces");
        String badReviewInfo3 = test.testName("o", "Review info is too short");

        reviewCreation(member, materialReviewed, reviewInfo1, reviews);
        reviewCreation(member, materialReviewed, reviewInfo2, reviews);
        reviewCreation(member, materialReviewed, reviewInfo3, reviews);
        reviewCreation(member, materialReviewed, badReviewInfo1, reviews);
        reviewCreation(member, materialReviewed, badReviewInfo2, reviews);
        reviewCreation(member, materialReviewed, badReviewInfo3, reviews);

        success += test.result().successes();
        failures += test.result().failures();

        return reviews;
    }

    /**
     * Returns the test results containing the number of successes and failures.
     * @return TestResults object with successes and failures
     */
    public TestResults result() {
        return new TestResults(success, failures);
    }

    /**
     * Creates a review if the provided info is valid.
     * @param member The member creating the review
     * @param materialReviewed The material being reviewed
     * @param info The review text
     * @param reviews The list to add the review to
     */
    private void reviewCreation(Member member, String materialReviewed,
                                String info, ArrayList<Review> reviews) {
        if (info != null) {
            reviews.add(new Review(info, materialReviewed, member));
        }
    }
}
