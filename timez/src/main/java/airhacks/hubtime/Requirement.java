package airhacks.hubtime;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/// Generated from the capability spec in [airhacks.hubtime] — do not edit.
/// Marks the boundary method or test that realizes the given requirement statements.
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Requirement {

    /// One constant per statement id in the spec's `## Requirements`.
    enum Rn {
        /// When a user requests the hub times, the BC shall list one hub line for each hub.
        R1_1("R1.1", "When a user requests the hub times, the BC shall list one hub line for each hub."),
        /// The BC shall show the hub name and the local time of the hub in each hub line.
        R1_2("R1.2", "The BC shall show the hub name and the local time of the hub in each hub line."),
        /// The BC shall show each local time as a 24-hour time in the form `HH:mm`.
        R1_3("R1.3", "The BC shall show each local time as a 24-hour time in the form `HH:mm`."),
        /// The BC shall show in each hub line the difference between the hub time and the user's time as signed hours and minutes, such as `+4:30`, `-6:00`, `+0:00`.
        R1_4("R1.4", "The BC shall show in each hub line the difference between the hub time and the user's time as signed hours and minutes, such as `+4:30`, `-6:00`, `+0:00`."),
        /// While a hub is on the calendar day after the user's calendar day, the BC shall mark the hub line with `+1d`.
        R1_5("R1.5", "While a hub is on the calendar day after the user's calendar day, the BC shall mark the hub line with `+1d`."),
        /// While a hub is on the calendar day before the user's calendar day, the BC shall mark the hub line with `-1d`.
        R1_6("R1.6", "While a hub is on the calendar day before the user's calendar day, the BC shall mark the hub line with `-1d`."),
        /// The BC shall order the hub lines from west to east, ascending by the current UTC offset of each hub.
        R1_7("R1.7", "The BC shall order the hub lines from west to east, ascending by the current UTC offset of each hub."),
        /// The BC shall show a reference line with the user's time zone and the user's local time before the first hub line.
        R1_8("R1.8", "The BC shall show a reference line with the user's time zone and the user's local time before the first hub line."),
        /// The BC shall take the user's time zone from the system the BC runs on.
        R1_9("R1.9", "The BC shall take the user's time zone from the system the BC runs on."),
        /// If the user passes any input, then the BC shall reject the request with a message that names the unexpected input.
        R1_10("R1.10", "If the user passes any input, then the BC shall reject the request with a message that names the unexpected input."),
        /// The BC shall know exactly these 10 hubs: San Francisco, New York, São Paulo, London, Frankfurt, Dubai, Mumbai, Singapore, Tokyo, Sydney.
        R2_1("R2.1", "The BC shall know exactly these 10 hubs: San Francisco, New York, São Paulo, London, Frankfurt, Dubai, Mumbai, Singapore, Tokyo, Sydney.");

        private final String id;
        private final String statement;
        Rn(String id, String statement) { this.id = id; this.statement = statement; }
        public String statement() { return statement; }
        @Override public String toString() { return id; }
    }

    Rn[] value();
}
