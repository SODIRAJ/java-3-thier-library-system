package comp2450.model;

import com.google.common.base.Preconditions;

/**
 * Represents a review submitted by a library member for a specific material.
 * Stores the review content, the name of the material being reviewed, and the member's data.
 * This class uses a record structure for immutability and simplicity.
 */
public record Review(String reviewInfo, String materialReviewed, Member member) {

    /**
     * Constructs a Review object with validation.
     * Ensures all fields are properly initialized and meet basic requirements.
     *
     * @param reviewInfo       the content of the review
     * @param materialReviewed the name of the material being reviewed
     * @param member           the data of the member submitting the review
     */
    public Review(String reviewInfo, String materialReviewed, Member member) {
        this.reviewInfo = reviewInfo;
        this.materialReviewed = materialReviewed;
        this.member = member;
        validateReview(); // Validate input data
    }

    /**
     * Validates the review data.
     * Ensures that none of the fields are null and that they meet minimum length requirements.
     */
    private void validateReview() {
        Preconditions.checkNotNull(this.reviewInfo, "Review Information should not be null");
        Preconditions.checkState(this.reviewInfo.length() >= 2, "Review Information is too short.");

        Preconditions.checkNotNull(materialReviewed, "The item to be reviewed can't be null.");
        Preconditions.checkState(materialReviewed.length() > 1, "Item to be reviewed is invalid.");

        Preconditions.checkNotNull(member, "Member name should not be null");
    }
}
