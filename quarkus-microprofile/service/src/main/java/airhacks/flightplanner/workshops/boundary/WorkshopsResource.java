package airhacks.flightplanner.workshops.boundary;

import static airhacks.flightplanner.workshops.Requirement.Rn.*;
import airhacks.flightplanner.workshops.Requirement;
import airhacks.flightplanner.workshops.control.Rejections;
import airhacks.flightplanner.workshops.control.Workshops;
import airhacks.flightplanner.workshops.entity.Workshop;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.JsonObject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

@Path("workshops")
@ApplicationScoped
@RunOnVirtualThread
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class WorkshopsResource {

    @Inject
    Workshops workshops;

    @POST
    @Requirement({ R4_1, R4_2, R4_3, R4_4, R4_5, R4_6, R4_7, R4_8, R4_9 })
    public Response addWorkshop(JsonObject json) {
        var violations = Workshop.violations(json, this.workshops.today());
        if (!violations.isEmpty()) {
            throw Rejections.invalid(violations);
        }
        var workshop = this.workshops.save(Workshop.fromJSON(json));
        return Response.status(Status.CREATED).entity(toJSON(workshop)).build();
    }

    @DELETE
    @Path("{id}")
    @Requirement({ R5_1, R5_2, R5_3 })
    public Response removeWorkshop(@PathParam("id") long id) {
        this.workshops.remove(id);
        return Response.noContent().build();
    }

    @GET
    @Requirement({ R6_1, R6_2, R6_3, R6_4 })
    public Response listWorkshops() {
        var upcoming = this.workshops.upcoming().stream().map(this::toJSON);
        return Response.ok(Listing.of("workshops", upcoming, "no workshop is planned")).build();
    }

    JsonObject toJSON(Workshop workshop) {
        return workshop.toJSON(this.workshops.venueOf(workshop));
    }
}
