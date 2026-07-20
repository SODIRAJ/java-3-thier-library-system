package comp2450.model;

import com.google.common.base.Preconditions;

/**
 * Represents a 2D coordinate with non-negative x and y values.
 */
public record Coordinate(int x, int y) {

    /**
     * Constructs a Coordinate with the given x and y values.
     * Validates that both values are non-negative.
     *
     * @param x the horizontal position
     * @param y the vertical position
     */
    public Coordinate(int x, int y) {
        this.x = x;
        this.y = y;
        validateCoordinate();
    }

    /**
     * Checks if this coordinate is equal to another object.
     * Two coordinates are equal if their x and y values match.
     *
     * @param o the object to compare
     * @return true if the coordinates match, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Coordinate)) return false;
        Coordinate c = (Coordinate) o;
        return x == c.x && y == c.y;
    }

    /**
     * Validates that both x and y are non-negative.
     * Throws an exception if either value is invalid.
     */
    private void validateCoordinate() {
        Preconditions.checkState(x >= 0, "X coordinate must be non-negative.");
        Preconditions.checkState(y >= 0, "Y coordinate must be non-negative.");
    }
}