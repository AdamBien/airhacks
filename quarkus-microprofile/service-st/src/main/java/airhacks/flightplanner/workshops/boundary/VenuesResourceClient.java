package airhacks.flightplanner.workshops.boundary;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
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

@Path("venues")
@RegisterRestClient(configKey = "base_uri")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface VenuesResourceClient {

    @POST
    Response addVenue(JsonObject venue);

    @PUT
    @Path("{id}/transfer-buffer")
    Response changeBuffer(@PathParam("id") long id, JsonObject change);

    @GET
    Response listVenues();
}
