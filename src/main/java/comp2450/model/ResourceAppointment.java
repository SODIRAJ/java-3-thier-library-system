package comp2450.model;

import com.google.common.base.Preconditions;
import comp2450.exception.InvalidDateException;
import comp2450.exception.InvalidMemberException;

import java.time.LocalDateTime;

/**
 * Represents an appointment for a resource booked by a member.
 * Ensures that the appointment has valid start and end times,
 * and that the associated member is not null.
 */
public class ResourceAppointment {

    // The member who booked the resource
    private final Member member;

    // The start time of the appointment
    private final LocalDateTime startTime;

    // The end time of the appointment
    private final LocalDateTime endTime;

    /**
     * Constructs a ResourceAppointment with the specified member, start time, and end time.
     * Validates that none of the fields are null and that the start time is before the end time.
     *
     * @param member the member who booked the resource
     * @param start  the start time of the appointment
     * @param end    the end time of the appointment
     */
    public ResourceAppointment(Member member, LocalDateTime start, LocalDateTime end) {
        this.member = member;
        this.startTime = start;
        this.endTime = end;
        validateAppointments(); // Validate appointment integrity
    }

    public static  class  ResourceAppointmentBuilder{
        private  Member member;

        private  LocalDateTime startTime;

        private  LocalDateTime endTime;

        public ResourceAppointmentBuilder() {
        }

        public ResourceAppointmentBuilder member(Member member) throws InvalidMemberException {
            if (member == null){
                throw  new InvalidMemberException();
            }

            this.member = member;
            return this;
        }

        public ResourceAppointmentBuilder startDate(LocalDateTime startTime) throws InvalidDateException {
            if (startTime==null){
                throw  new InvalidDateException();
            }

            this.startTime = startTime;
            return this;
        }

        public ResourceAppointmentBuilder endDate(LocalDateTime endTime) throws InvalidDateException {
            if (endTime == null){
                throw  new InvalidDateException();
            }

            this.endTime = endTime;
            return this;
        }

        public  ResourceAppointment build(){
            return  new ResourceAppointment(member,startTime,endTime);
        }
    }

    /**
     * Returns the member who booked the appointment.
     * Also, re-validates the appointment state.
     *
     * @return the associated member
     */
    public Member getMember() {
        validateAppointments();
        return member;
    }

    /**
     * Returns the start time of the appointment.
     * Also, re-validates the appointment state.
     *
     * @return the start time
     */
    public LocalDateTime getStartTime() {
        validateAppointments();
        return startTime;
    }

    /**
     * Returns the end time of the appointment.
     * Also, re-validates the appointment state.
     *
     * @return the end time
     */
    public LocalDateTime getEndTime() {
        validateAppointments();
        return endTime;
    }

    /**
     * Validates the internal state of the appointment.
     * Ensures that member, startTime, and endTime are not null,
     * and that the start time is before the end time.
     * Throws an exception if any condition is violated.
     */
    public void validateAppointments() {
        Preconditions.checkNotNull(member, "Member cannot be null");
        Preconditions.checkNotNull(startTime, "Start time cannot be null");
        Preconditions.checkNotNull(endTime, "End time cannot be null");
        Preconditions.checkState(startTime.isBefore(endTime), "Start time must be before end time");
    }
}