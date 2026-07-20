package comp2450.logic;
import comp2450.UI.TimeAllocation;
import comp2450.model.Resources;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
/**
 * TimeManagement handles generation and filtering of time slots
 * for booking resources.txt across daily and weekly schedules.
 */
public class TimeManagement {

    /**
     * Returns the list of available time slots for today.
     * Only includes slots starting after the current time and before 8:30 AM.
     *
     * @return the list of valid TimeSlot objects for today
     */
    public ArrayList<TimeAllocation> dailyTimeSlots(Resources resources) {
        ArrayList<TimeAllocation> bookedSlots = new ArrayList<>();
        LocalDate date = LocalDate.now();
        LocalTime now = LocalTime.now();
        LocalTime time = LocalTime.of(8, 30); // Start at 8:30 AM

        for (int i = 0; i < 8; i++) {
            if (now.isBefore(time)) {
                LocalDateTime startTime = date.atTime(time);
                LocalDateTime endTime = date.atTime(time.plusMinutes(55));

                if (!resources.isAvailableDate(startTime, endTime)) {
                    bookedSlots.add(new TimeAllocation(date, time, time.plusMinutes(55)));
                }
            }
            time = time.plusHours(1);
        }

        return bookedSlots;
    }

    /**
     * Returns the list of available time slots for a specific date,
     * skipping slots that start before the given time or end after 5:30 PM.
     *
     * @param date the date for which to generate slots
     * @param now  the current time used to filter out past slots
     * @return the list of valid TimeSlot objects for the given date
     */
    private ArrayList<TimeAllocation> dailyTimeSlots(LocalDate date, LocalTime now) {
        ArrayList<TimeAllocation> slots = new ArrayList<>();
        LocalTime start = LocalTime.of(7, 30);
        LocalTime endLimit = LocalTime.of(16, 30);

        for (int i = 0; i < 9; i++) {
            LocalTime slotStart = start.plusHours(i);
            LocalTime slotEnd = slotStart.plusMinutes(55);

            if (slotStart.isAfter(now) && slotEnd.isBefore(endLimit)) {
                slots.add(new TimeAllocation(date, slotStart, slotEnd));
            }
        }

        return slots;
    }

    /**
     * Returns the next X available time slots that start after the specified time.
     * Searches across the next 7 days.
     *
     * @param after the time after which slots should be considered
     * @param x     the number of slots to return
     * @return the list of next X available TimeSlot objects
     */
    public ArrayList<TimeAllocation> getNextXAvailableAfter(LocalTime after, int x, Resources resources) {
        ArrayList<TimeAllocation> result = new ArrayList<>();
        ArrayList<TimeAllocation> slots = getAvailableSlotsForNextWeek(resources);

        for (TimeAllocation slot : slots) {
            if (slot.startTime().isAfter(after)) {
                result.add(slot);
            }
            if (result.size() == x) {
                return result;
            }
        }

        return result;
    }

    /**
     * Returns the list of all available time slots for the next 7 days.
     * Filters out past slots for today and starts from 7:30 AM for future days.
     *
     * @return the list of TimeSlot objects across the next week
     */
    public ArrayList<TimeAllocation> getAvailableSlotsForNextWeek(Resources resources) {
        ArrayList<TimeAllocation> allSlots = new ArrayList<>();
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        for (int i = 0; i < 7; i++) {
            LocalDate date = today.plusDays(i);
            List<TimeAllocation> dailySlots;

            if (i == 0) {
                // For today, skip past slots
                dailySlots = dailyTimeSlots(date, now);
            } else {
                // For future days, start from 7:30 AM
                dailySlots = dailyTimeSlots(date, LocalTime.of(7, 30));
            }

            for (TimeAllocation slot : dailySlots) {
                LocalDateTime startTime = slot.date().atTime(slot.startTime());
                LocalDateTime endTime = slot.date().atTime(slot.endTime());

                if (!resources.isAvailableDate(startTime, endTime)) {
                    allSlots.add(slot);
                }
            }


           // allSlots.addAll(dailySlots);
        }

        return allSlots;
    }


}
