package comp2450.model;

import com.google.common.base.Preconditions;
import comp2450.exception.InvalidMemberException;

/**
 * Represents a member who is on a waitlist for a specific library resource.
 * Stores the member's email, the resource they are waiting for, and their position in the queue.
 */
public class MemberWaitlist {

    private final Member member;
    private int position;

    /**
     * Constructs a MemberWaitlist object with the given email and resource name.
     *
     * @param member    the member's email address
     */
    public MemberWaitlist(Member member) {
        this.member = member;
    }

    public static  class  MemberWaitlistBuilder{
        private  Member member;

        public MemberWaitlistBuilder() {
        }

        public MemberWaitlistBuilder member(Member member) throws InvalidMemberException {
            if (member == null){
                throw  new InvalidMemberException();
            }

            this.member = member;
            return this;
        }

        public MemberWaitlist build(){
            return  new MemberWaitlist(member);
        }


    }

    /**
     * Sets the member's position in the waitlist.
     * Triggers validation after updating.
     *
     * @param position the new position in the waitlist
     */
    public void setPosition(int position) {
        this.position = position;
        validateMemberWaitlist();
    }

    /**
     * Returns the member's data.
     * Triggers validation before returning.
     *
     * @return the email address
     */
    public Member getMember() {
        validateMemberWaitlist();
        return member;
    }

    /**
     * Returns the member's position.
     * Triggers validation before returning.
     *
     * @return the position
     */
    public int getPosition() {
        validateMemberWaitlist();
        return position;
    }

    /**
     * Validates the member's waitlist data.
     * Ensures email and resource are not null and meet minimum length requirements.
     */
    private void validateMemberWaitlist() {
        Preconditions.checkNotNull(member, "member cant be null");
        Preconditions.checkState(position != 0, "The position can't be zero");
    }
}
