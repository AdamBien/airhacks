package airhacks.flightplanner.workshops.boundary;

import static airhacks.flightplanner.workshops.Requirement.Rn.*;
import airhacks.flightplanner.workshops.Requirement;
import airhacks.flightplanner.workshops.control.Rejections;
import airhacks.flightplanner.workshops.control.Venues;
import airhacks.flightplanner.workshops.entity.Venue;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.JsonObject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

@Path("venues")
@ApplicationScoped
@RunOnVirtualThread
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class VenuesResource {

    @Inject
    Venues venues;

    @POST
    @Requirement({ R1_1, R1_2, R1_3, R1_4, R1_5 })
    public Response addVenue(JsonObject json) {
        var violations = Venue.violations(json);
        if (!violations.isEmpty()) {
            throw Rejections.invalid(violations);
        }
        var venue = this.venues.save(Venue.fromJSON(json));
        return Response.status(Status.CREATED).entity(venue.toJSON()).build();
    }

    @PUT
    @Path("{id}/transfer-buffer")
    @Requirement({ R2_1, R2_2, R2_3 })
    public Response changeBuffer(@PathParam("id") long id, JsonObject json) {
        var violations = Venue.transferBufferViolations(json);
        if (!violations.isEmpty()) {
            throw Rejections.invalid(violations);
        }
        var venue = this.venues.changeBuffer(id, Venue.transferBuffer(json));
        return Response.ok(venue.toJSON()).build();
    }

    @GET
    @Requirement({ R3_1, R3_2, R3_3 })
    public Response listVenues() {
        var venues = this.venues.all().stream().map(Venue::toJSON);
        return Response.ok(Listing.of("venues", venues, "no venue is kept")).build();
    }
}
