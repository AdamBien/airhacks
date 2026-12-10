package airhacks.flightplanner.workshops;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/// Generated from the capability spec in [airhacks.flightplanner.workshops] — do not edit.
/// Marks the boundary method or test that realizes the given requirement statements.
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Requirement {

    /// One constant per statement id in the spec's `## Requirements`.
    enum Rn {
        /// When an organizer adds a venue with a name and a transfer buffer, the BC shall keep the venue.
        R1_1("R1.1", "When an organizer adds a venue with a name and a transfer buffer, the BC shall keep the venue."),
        /// If the name is empty, then the BC shall reject the venue and name the name as invalid.
        R1_2("R1.2", "If the name is empty, then the BC shall reject the venue and name the name as invalid."),
        /// If the transfer buffer is not a whole number of minutes above 0, then the BC shall reject the venue and name the transfer buffer as invalid.
        R1_3("R1.3", "If the transfer buffer is not a whole number of minutes above 0, then the BC shall reject the venue and name the transfer buffer as invalid."),
        /// If the name and the transfer buffer are both invalid, then the BC shall name both in the rejection.
        R1_4("R1.4", "If the name and the transfer buffer are both invalid, then the BC shall name both in the rejection."),
        /// If a venue with the same name exists, then the BC shall reject the venue and say that the venue exists.
        R1_5("R1.5", "If a venue with the same name exists, then the BC shall reject the venue and say that the venue exists."),
        /// When an organizer changes the transfer buffer of a venue, the BC shall apply the new transfer buffer to all workshops at that venue.
        R2_1("R2.1", "When an organizer changes the transfer buffer of a venue, the BC shall apply the new transfer buffer to all workshops at that venue."),
        /// If the new transfer buffer is not a whole number of minutes above 0, then the BC shall reject the change and name the transfer buffer as invalid.
        R2_2("R2.2", "If the new transfer buffer is not a whole number of minutes above 0, then the BC shall reject the change and name the transfer buffer as invalid."),
        /// If the venue does not exist, then the BC shall reject the change and report the venue as unknown.
        R2_3("R2.3", "If the venue does not exist, then the BC shall reject the change and report the venue as unknown."),
        /// When an organizer asks for the venues, the BC shall return all venues, each with its name and its transfer buffer.
        R3_1("R3.1", "When an organizer asks for the venues, the BC shall return all venues, each with its name and its transfer buffer."),
        /// The BC shall order the venues by name, alphabetically.
        R3_2("R3.2", "The BC shall order the venues by name, alphabetically."),
        /// If no venue is kept, then the BC shall say that no venue is kept.
        R3_3("R3.3", "If no venue is kept, then the BC shall say that no venue is kept."),
        /// When an organizer adds a workshop with a date and a venue, the BC shall keep the workshop with a start of 10:00.
        R4_1("R4.1", "When an organizer adds a workshop with a date and a venue, the BC shall keep the workshop with a start of 10:00."),
        /// When an organizer adds a workshop without an end, the BC shall keep the workshop with an end of 18:00.
        R4_2("R4.2", "When an organizer adds a workshop without an end, the BC shall keep the workshop with an end of 18:00."),
        /// When an organizer adds a workshop with an end of 18:00 or 20:00, the BC shall keep the workshop with that end.
        R4_3("R4.3", "When an organizer adds a workshop with an end of 18:00 or 20:00, the BC shall keep the workshop with that end."),
        /// If the date is today or earlier, then the BC shall reject the workshop and name the date as invalid.
        R4_4("R4.4", "If the date is today or earlier, then the BC shall reject the workshop and name the date as invalid."),
        /// If the end is neither 18:00 nor 20:00, then the BC shall reject the workshop and name the end as invalid.
        R4_5("R4.5", "If the end is neither 18:00 nor 20:00, then the BC shall reject the workshop and name the end as invalid."),
        /// If the date or the venue is missing, then the BC shall reject the workshop and name the missing part.
        R4_6("R4.6", "If the date or the venue is missing, then the BC shall reject the workshop and name the missing part."),
        /// If more than one part is invalid or missing, then the BC shall name every such part in the rejection.
        R4_7("R4.7", "If more than one part is invalid or missing, then the BC shall name every such part in the rejection."),
        /// If the venue does not exist, then the BC shall reject the workshop and report the venue as unknown.
        R4_8("R4.8", "If the venue does not exist, then the BC shall reject the workshop and report the venue as unknown."),
        /// If a workshop exists on the same date, then the BC shall reject the workshop and say that the date is taken.
        R4_9("R4.9", "If a workshop exists on the same date, then the BC shall reject the workshop and say that the date is taken."),
        /// While no flight is curated for a workshop, when an organizer removes the workshop, the BC shall no longer keep it.
        R5_1("R5.1", "While no flight is curated for a workshop, when an organizer removes the workshop, the BC shall no longer keep it."),
        /// If flights are curated for the workshop, then the BC shall reject the removal and say that flights exist.
        R5_2("R5.2", "If flights are curated for the workshop, then the BC shall reject the removal and say that flights exist."),
        /// If the workshop does not exist, then the BC shall reject the removal and report the workshop as unknown.
        R5_3("R5.3", "If the workshop does not exist, then the BC shall reject the removal and report the workshop as unknown."),
        /// When an organizer asks for the workshops, the BC shall return every workshop dated today or later, each with date, end, venue and transfer buffer.
        R6_1("R6.1", "When an organizer asks for the workshops, the BC shall return every workshop dated today or later, each with date, end, venue and transfer buffer."),
        /// The BC shall order the returned workshops by date, earliest first.
        R6_2("R6.2", "The BC shall order the returned workshops by date, earliest first."),
        /// The BC shall not return a workshop dated before today.
        R6_3("R6.3", "The BC shall not return a workshop dated before today."),
        /// If no workshop is dated today or later, then the BC shall say that no workshop is planned.
        R6_4("R6.4", "If no workshop is dated today or later, then the BC shall say that no workshop is planned.");

        private final String id;
        private final String statement;

        Rn(String id, String statement) {
            this.id = id;
            this.statement = statement;
        }

        public String statement() {
            return statement;
        }

        @Override
        public String toString() {
            return id;
        }
    }

    Rn[] value();
}
