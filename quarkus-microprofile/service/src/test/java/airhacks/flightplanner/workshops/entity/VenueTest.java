package airhacks.flightplanner.workshops.entity;

import static org.assertj.core.api.Assertions.assertThat;
import java.io.StringReader;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import jakarta.json.Json;

class VenueTest {

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            {"transferBufferMinutes":1}      | true
            {"transferBufferMinutes":0}      | false
            {"transferBufferMinutes":-5}     | false
            {"transferBufferMinutes":12.5}   | false
            {"transferBufferMinutes":"60"}   | false
            {"transferBufferMinutes":null}   | false
            {"transferBufferMinutes":99999999999} | false
            {}                               | false
            """)
    void transferBufferIsAWholeNumberOfMinutesAboveZero(String venue, boolean valid) {
        try (var reader = Json.createReader(new StringReader(venue))) {
            var violations = Venue.transferBufferViolations(reader.readObject());

            assertThat(violations).isEqualTo(valid ? List.of() : List.of("transfer buffer is invalid"));
        }
    }
}
