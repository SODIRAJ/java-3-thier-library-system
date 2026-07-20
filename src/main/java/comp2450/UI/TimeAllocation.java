package comp2450.UI;

import com.google.common.base.Preconditions;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Represents a time slot with a specific date, start time, and end time.
 * Used for scheduling and resource booking in the library system.
 */
public record TimeAllocation(LocalDate date, LocalTime startTime, LocalTime endTime) {

    /**
     * Constructs a TimeSlot with the specified date, start time, and end time.
     *
     * @param date      the date of the time slot
     * @param startTime the start time of the slot
     * @param endTime   the end time of the slot
     */
    public TimeAllocation(LocalDate date, LocalTime startTime, LocalTime endTime) {
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        validateTimeAllocation();
    }


    /**
     * Validates the integrity of a time allocation by ensuring all required fields are present
     * and that the start time occurs before the end time.
     *
     * @throws NullPointerException  if date, startTime, or endTime is null
     * @throws IllegalStateException if startTime is not before endTime
     */

    public void validateTimeAllocation() {
        Preconditions.checkNotNull(date, "Date must not be null.");
        Preconditions.checkNotNull(startTime, "Start time must not be null.");
        Preconditions.checkNotNull(endTime, "End time must not be null.");
        Preconditions.checkState(startTime.isBefore(endTime), "Start time must be before end time.");
    }

}
