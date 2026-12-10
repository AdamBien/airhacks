package airhacks.flightplanner.workshops.entity;

import static org.assertj.core.api.Assertions.assertThat;
import java.io.StringReader;
import java.time.LocalDate;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import jakarta.json.Json;

class WorkshopTest {

    static final LocalDate TODAY = LocalDate.of(2026, 12, 10);

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            {"date":"2026-12-11","venue":1}               | ''
            {"date":"2026-12-11","venue":1,"end":null}    | ''
            {"date":"2026-12-09","venue":1}               | date is invalid
            {"date":"tomorrow","venue":1}                 | date is invalid
            {"date":20261211,"venue":1}                   | date is invalid
            {"date":null,"venue":1}                       | date is missing
            {"date":"2026-12-11","venue":"loft"}          | venue is invalid
            {"date":"2026-12-11","venue":1.5}             | venue is invalid
            {"date":"2026-12-11","venue":1,"end":"18:30"} | end is invalid
            {"date":"2026-12-11","venue":1,"end":"late"}  | end is invalid
            {"date":"2026-12-11","venue":1,"end":20}      | end is invalid
            """)
    void violationsNameEveryInvalidOrMissingPart(String workshop, String violations) {
        try (var reader = Json.createReader(new StringReader(workshop))) {
            var named = Workshop.violations(reader.readObject(), TODAY);

            assertThat(String.join(", ", named)).isEqualTo(violations);
        }
    }
}
