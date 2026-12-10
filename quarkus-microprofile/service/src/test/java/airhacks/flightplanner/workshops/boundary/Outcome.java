package airhacks.flightplanner.workshops.boundary;

import java.io.StringReader;
import java.util.function.Supplier;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

record Outcome(int status, Object entity) {

    static Outcome of(Supplier<Response> operation) {
        try {
            return of(operation.get());
        } catch (WebApplicationException rejection) {
            return of(rejection.getResponse());
        }
    }

    static Outcome of(Response response) {
        return new Outcome(response.getStatus(), response.getEntity());
    }

    static JsonObject json(String content) {
        try (var reader = Json.createReader(new StringReader(content))) {
            return reader.readObject();
        }
    }

    Outcome part(String name) {
        return this.entity instanceof JsonObject json ? new Outcome(this.status, json.getString(name)) : this;
    }
}
