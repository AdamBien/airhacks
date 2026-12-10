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
import airhacks.flightplanner.workshops.Requirement;
import airhacks.flightplanner.workshops.control.Venues;
import airhacks.flightplanner.workshops.control.WorkshopsFixture;
import jakarta.json.JsonObject;

class VenuesResourceTest {

    static final LocalDate TODAY = LocalDate.of(2026, 12, 10);
    static final String LOFT = """
            {"name":"airhacks loft","transferBufferMinutes":60}
            """;
    static final String GARAGE = """
            {"name":"Munich garage","transferBufferMinutes":45}
            """;
    static final String HALL = """
            {"name":"Zenit hall","transferBufferMinutes":30}
            """;

    VenuesResource venues;
    WorkshopsResource workshops;

    @BeforeEach
    void wire() {
        this.venues = new VenuesResource();
        this.venues.venues = new Venues();
        this.workshops = new WorkshopsResource();
        this.workshops.workshops = WorkshopsFixture.workshops(this.venues.venues, new Flights(), TODAY);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("addVenueCases")
    void addVenue(Requirement.Rn requirement, String venue, int status, Object entity) {
        this.venues.addVenue(json(LOFT));

        var outcome = Outcome.of(() -> this.venues.addVenue(json(venue)));

        assertThat(outcome).as(requirement.statement()).isEqualTo(new Outcome(status, entity));
    }

    static Stream<Arguments> addVenueCases() {
        return Stream.of(
                arguments(R1_1, GARAGE, 201, json("""
                        {"id":2,"name":"Munich garage","transferBufferMinutes":45}
                        """)),
                arguments(R1_2, """
                        {"name":"","transferBufferMinutes":45}
                        """, 400, "name is invalid"),
                arguments(R1_3, """
                        {"name":"Munich garage","transferBufferMinutes":0}
                        """, 400, "transfer buffer is invalid"),
                arguments(R1_4, """
                        {"name":" ","transferBufferMinutes":-5}
                        """, 400, "name is invalid, transfer buffer is invalid"),
                arguments(R1_5, LOFT, 409, "venue exists"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("changeBufferCases")
    void changeBuffer(Requirement.Rn requirement, long venue, String change, int status, Object entity,
            List<Integer> transferBuffers) {
        this.venues.addVenue(json(LOFT));
        this.workshops.addWorkshop(json("""
                {"date":"2027-01-15","venue":1}
                """));
        this.workshops.addWorkshop(json("""
                {"date":"2027-02-01","venue":1}
                """));

        var outcome = Outcome.of(() -> this.venues.changeBuffer(venue, json(change)));

        assertThat(outcome).as(requirement.statement()).isEqualTo(new Outcome(status, entity));
        assertThat(listedTransferBuffers()).as(requirement.statement()).isEqualTo(transferBuffers);
    }

    static Stream<Arguments> changeBufferCases() {
        return Stream.of(
                arguments(R2_1, 1, """
                        {"transferBufferMinutes":45}
                        """, 200, json("""
                        {"id":1,"name":"airhacks loft","transferBufferMinutes":45}
                        """), List.of(45, 45)),
                arguments(R2_2, 1, """
                        {"transferBufferMinutes":0}
                        """, 400, "transfer buffer is invalid", List.of(60, 60)),
                arguments(R2_3, 42, """
                        {"transferBufferMinutes":45}
                        """, 404, "unknown venue", List.of(60, 60)));
    }

    List<Integer> listedTransferBuffers() {
        var listing = (JsonObject) this.workshops.listWorkshops().getEntity();
        return listing.getJsonArray("workshops").getValuesAs(JsonObject.class).stream()
                .map(VenuesResourceTest::transferBuffer)
                .toList();
    }

    static int transferBuffer(JsonObject workshop) {
        return workshop.getJsonObject("venue").getInt("transferBufferMinutes");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("listVenuesCases")
    void listVenues(Requirement.Rn requirement, List<String> kept, JsonObject listing) {
        var added = kept.stream()
                .map(Outcome::json)
                .map(this.venues::addVenue)
                .toList();

        var outcome = Outcome.of(this.venues::listVenues);

        assertThat(added).hasSameSizeAs(kept);
        assertThat(outcome).as(requirement.statement()).isEqualTo(new Outcome(200, listing));
    }

    static Stream<Arguments> listVenuesCases() {
        return Stream.of(
                arguments(R3_1, List.of(LOFT), json("""
                        {"venues":[{"id":1,"name":"airhacks loft","transferBufferMinutes":60}]}
                        """)),
                arguments(R3_2, List.of(HALL, LOFT, GARAGE), json("""
                        {"venues":[
                            {"id":2,"name":"airhacks loft","transferBufferMinutes":60},
                            {"id":3,"name":"Munich garage","transferBufferMinutes":45},
                            {"id":1,"name":"Zenit hall","transferBufferMinutes":30}]}
                        """)),
                arguments(R3_3, List.of(), json("""
                        {"venues":[],"message":"no venue is kept"}
                        """)));
    }
}
