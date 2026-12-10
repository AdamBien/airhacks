package airhacks.flightplanner.workshops.boundary;

import java.util.stream.Stream;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.stream.JsonCollectors;

interface Listing {

    String MESSAGE = "message";

    static JsonObject of(String name, Stream<JsonObject> items, String emptyMessage) {
        var array = items.collect(JsonCollectors.toJsonArray());
        var listing = Json.createObjectBuilder().add(name, array);
        if (array.isEmpty()) {
            listing.add(MESSAGE, emptyMessage);
        }
        return listing.build();
    }
}
