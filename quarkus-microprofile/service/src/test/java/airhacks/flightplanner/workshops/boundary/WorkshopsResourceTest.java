package airhacks.flightplanner.workshops.boundary;

import static airhacks.flightplanner.workshops.Requirement.Rn.*;
import static airhacks.flightplanner.workshops.boundary.Outcome.json;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import airhacks.flightplanner.flights.control.Flights;
import airhacks.flightplanner.flights.entity.Flight;
import airhacks.flightplanner.workshops.Requirement;
import airhacks.flightplanner.workshops.control.Venues;
import airhacks.flightplanner.workshops.control.WorkshopsFixture;
import jakarta.json.JsonObject;

class WorkshopsResourceTest {

    static final LocalDate TODAY = LocalDate.of(2026, 12, 10);
    static final String LOFT = """
            {"id":1,"name":"airhacks loft","transferBufferMinutes":60}
            """;
    static final String MARCH = """
            {"id":1,"date":"2027-03-01","start":"10:00","end":"20:00","venue":%s}
            """.formatted(LOFT);
    static final String FEBRUARY = """
            {"id":2,"date":"2027-02-01","start":"10:00","end":"18:00","venue":%s}
            """.formatted(LOFT);
    static final String JANUARY = """
            {"id":3,"date":"2027-01-15","start":"10:00","end":"18:00","venue":%s}
            """.formatted(LOFT);

    Flights flights;
    WorkshopsResource workshops;

    @BeforeEach
    void wire() {
        var venues = new VenuesResource();
        venues.venues = new Venues();
        venues.addVenue(json(LOFT));
        this.flights = new Flights();
        this.workshops = new WorkshopsResource();
        this.workshops.workshops = WorkshopsFixture.workshops(venues.venues, this.flights, TODAY);
        this.workshops.addWorkshop(json("""
                {"date":"2027-03-01","venue":1,"end":"20:00"}
                """));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("addWorkshopCases")
    void addWorkshop(Requirement.Rn requirement, String workshop, int status, String part, String expected) {
        var outcome = Outcome.of(() -> this.workshops.addWorkshop(json(workshop)));

        assertThat(outcome.part(part)).as(requirement.statement()).isEqualTo(new Outcome(status, expected));
    }

    static Stream<Arguments> addWorkshopCases() {
        return Stream.of(
                arguments(R4_1, """
                        {"date":"2027-02-01","venue":1}
                        """, 201, "start", "10:00"),
                arguments(R4_2, """
                        {"date":"2027-02-01","venue":1}
                        """, 201, "end", "18:00"),
                arguments(R4_3, """
                        {"date":"2027-02-01","venue":1,"end":"20:00"}
                        """, 201, "end", "20:00"),
                arguments(R4_4, """
                        {"date":"2026-12-10","venue":1}
                        """, 400, "reason", "date is invalid"),
                arguments(R4_5, """
                        {"date":"2027-02-01","venue":1,"end":"19:00"}
                        """, 400, "reason", "end is invalid"),
                arguments(R4_6, """
                        {"date":"2027-02-01"}
                        """, 400, "reason", "venue is missing"),
                arguments(R4_7, """
                        {"date":"2026-12-01","end":"19:00"}
                        """, 400, "reason", "date is invalid, venue is missing, end is invalid"),
                arguments(R4_8, """
                        {"date":"2027-02-01","venue":42}
                        """, 409, "reason", "unknown venue"),
                arguments(R4_9, """
                        {"date":"2027-03-01","venue":1}
                        """, 409, "reason", "date is taken"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("removeWorkshopCases")
    void removeWorkshop(Requirement.Rn requirement, long workshop, boolean flightsCurated, int status, String reason,
            List<Integer> kept) {
        if (flightsCurated) {
            this.flights.save(Flight.of(1));
        }

        var outcome = Outcome.of(() -> this.workshops.removeWorkshop(workshop));

        assertThat(outcome).as(requirement.statement()).isEqualTo(new Outcome(status, reason));
        assertThat(listedIds()).as(requirement.statement()).isEqualTo(kept);
    }

    static Stream<Arguments> removeWorkshopCases() {
        return Stream.of(
                arguments(R5_1, 1, false, 204, null, List.of()),
                arguments(R5_2, 1, true, 409, "flights exist", List.of(1)),
                arguments(R5_3, 42, false, 404, "unknown workshop", List.of(1)));
    }

    List<Integer> listedIds() {
        var listing = (JsonObject) this.workshops.listWorkshops().getEntity();
        return listing.getJsonArray("workshops").getValuesAs(JsonObject.class).stream()
                .map(WorkshopsResourceTest::id)
                .toList();
    }

    static int id(JsonObject workshop) {
        return workshop.getInt("id");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("listWorkshopsCases")
    void listWorkshops(Requirement.Rn requirement, LocalDate today, JsonObject listing) {
        this.workshops.addWorkshop(json("""
                {"date":"2027-02-01","venue":1}
                """));
        this.workshops.addWorkshop(json("""
                {"date":"2027-01-15","venue":1}
                """));
        WorkshopsFixture.today(this.workshops.workshops, today);

        var outcome = Outcome.of(this.workshops::listWorkshops);

        assertThat(outcome).as(requirement.statement()).isEqualTo(new Outcome(200, listing));
    }

    static Stream<Arguments> listWorkshopsCases() {
        return Stream.of(
                arguments(R6_1, LocalDate.of(2027, 2, 1), listing(FEBRUARY, MARCH)),
                arguments(R6_2, TODAY, listing(JANUARY, FEBRUARY, MARCH)),
                arguments(R6_3, LocalDate.of(2027, 2, 2), listing(MARCH)),
                arguments(R6_4, LocalDate.of(2027, 3, 2), json("""
                        {"workshops":[],"message":"no workshop is planned"}
                        """)));
    }

    static JsonObject listing(String... workshops) {
        return json("""
                {"workshops":[%s]}
                """.formatted(String.join(",", workshops)));
    }
}
