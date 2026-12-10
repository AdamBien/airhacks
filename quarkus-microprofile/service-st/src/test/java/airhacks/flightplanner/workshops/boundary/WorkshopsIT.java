package airhacks.flightplanner.workshops.boundary;

import static org.assertj.core.api.Assertions.assertThat;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonObject;

/// Runs against a system that already keeps venues and workshops:
/// every test adds a venue with a unique name and removes the workshop it adds.
@QuarkusTest
class WorkshopsIT {

    @Inject
    @RestClient
    VenuesResourceClient venues;

    @Inject
    @RestClient
    WorkshopsResourceClient workshops;

    @Test
    @DisplayName("R1.1 R3.1 — an added venue is kept and listed with its name and transfer buffer")
    void addedVenueIsListed() {
        var name = uniqueName();

        var added = this.venues.addVenue(venue(name, 60));

        assertThat(added.getStatus()).isEqualTo(201);
        var listed = this.venues.listVenues().readEntity(JsonObject.class)
                .getJsonArray("venues").getValuesAs(JsonObject.class);
        assertThat(listed).contains(added.readEntity(JsonObject.class));
    }

    @Test
    @DisplayName("R1.4 — a rejected venue names every invalid part")
    void rejectedVenueNamesEveryInvalidPart() {
        var rejected = this.venues.addVenue(venue("", 0));

        assertThat(rejected.getStatus()).isEqualTo(400);
        assertThat(rejected.readEntity(String.class)).isEqualTo("name is invalid, transfer buffer is invalid");
    }

    @Test
    @DisplayName("R2.3 — a transfer buffer change for an unknown venue is rejected")
    void unknownVenueIsRejected() {
        var rejected = this.venues.changeBuffer(Long.MAX_VALUE, Json.createObjectBuilder()
                .add("transferBufferMinutes", 45)
                .build());

        assertThat(rejected.getStatus()).isEqualTo(404);
        assertThat(rejected.readEntity(String.class)).isEqualTo("unknown venue");
    }

    @Test
    @DisplayName("R4.2 R6.1 R4.9 R5.1 R5.3 — a workshop is added, listed, unique per date and removed")
    void workshopIsAddedListedAndRemoved() {
        var venue = this.venues.addVenue(venue(uniqueName(), 45)).readEntity(JsonObject.class);
        var date = distantDate();
        var workshop = Json.createObjectBuilder()
                .add("date", date.toString())
                .add("venue", venue.getJsonNumber("id").longValue())
                .build();

        var added = this.workshops.addWorkshop(workshop);

        assertThat(added.getStatus()).isEqualTo(201);
        var kept = added.readEntity(JsonObject.class);
        assertThat(kept).isEqualTo(Json.createObjectBuilder()
                .add("id", kept.getJsonNumber("id"))
                .add("date", date.toString())
                .add("start", "10:00")
                .add("end", "18:00")
                .add("venue", venue)
                .build());
        assertThat(listedWorkshops()).contains(kept);

        var second = this.workshops.addWorkshop(workshop);
        assertThat(second.getStatus()).isEqualTo(409);
        assertThat(second.readEntity(String.class)).isEqualTo("date is taken");

        var id = kept.getJsonNumber("id").longValue();
        assertThat(this.workshops.removeWorkshop(id).getStatus()).isEqualTo(204);
        assertThat(listedWorkshops()).doesNotContain(kept);
        assertThat(this.workshops.removeWorkshop(id).getStatus()).isEqualTo(404);
    }

    List<JsonObject> listedWorkshops() {
        return this.workshops.listWorkshops().readEntity(JsonObject.class)
                .getJsonArray("workshops").getValuesAs(JsonObject.class);
    }

    static JsonObject venue(String name, int transferBuffer) {
        return Json.createObjectBuilder()
                .add("name", name)
                .add("transferBufferMinutes", transferBuffer)
                .build();
    }

    static String uniqueName() {
        return "duke's garage " + UUID.randomUUID();
    }

    static LocalDate distantDate() {
        return LocalDate.now().plusDays(ThreadLocalRandom.current().nextLong(1_000, 1_000_000));
    }
}
