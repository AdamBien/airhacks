package airhacks.hubtime.boundary;

import static airhacks.hubtime.Requirement.Rn.*;

import java.time.Clock;
import java.time.ZonedDateTime;
import java.util.List;

import airhacks.hubtime.Requirement;
import airhacks.hubtime.control.Listing;

public interface Hubtimes {

    int REJECTED = 1;

    static void showHubtimes(List<String> input) {
        try {
            IO.println(showHubtimes(input, Clock.systemDefaultZone()));
        } catch (IllegalArgumentException rejection) {
            System.err.println(rejection.getMessage());
            System.exit(REJECTED);
        }
    }

    @Requirement({ R1_1, R1_2, R1_3, R1_4, R1_5, R1_6, R1_7, R1_8, R1_9, R1_10, R2_1 })
    static String showHubtimes(List<String> input, Clock clock) {
        if (!input.isEmpty())
            throw new IllegalArgumentException("unexpected input: " + String.join(" ", input));
        return String.join("\n", Listing.lines(ZonedDateTime.now(clock)));
    }
}
