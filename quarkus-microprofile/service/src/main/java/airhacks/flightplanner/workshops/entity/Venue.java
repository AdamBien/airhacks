package airhacks.flightplanner.workshops.entity;

import java.time.Duration;
import java.util.List;
import java.util.stream.Stream;
import jakarta.json.Json;
import jakarta.json.JsonNumber;
import jakarta.json.JsonObject;
import jakarta.json.JsonString;

public record Venue(long id, String name, Duration transferBuffer) {

    static final String ID = "id";
    static final String NAME = "name";
    static final String TRANSFER_BUFFER = "transferBufferMinutes";
    static final String NAME_INVALID = "name is invalid";
    static final String TRANSFER_BUFFER_INVALID = "transfer buffer is invalid";

    public static List<String> violations(JsonObject json) {
        return Stream.concat(nameViolations(json).stream(), transferBufferViolations(json).stream())
                .toList();
    }

    static List<String> nameViolations(JsonObject json) {
        return hasName(json) ? List.of() : List.of(NAME_INVALID);
    }

    public static List<String> transferBufferViolations(JsonObject json) {
        return hasTransferBuffer(json) ? List.of() : List.of(TRANSFER_BUFFER_INVALID);
    }

    static boolean hasName(JsonObject json) {
        return json.get(NAME) instanceof JsonString name && !name.getString().isBlank();
    }

    static boolean hasTransferBuffer(JsonObject json) {
        return json.get(TRANSFER_BUFFER) instanceof JsonNumber minutes
                && minutes.isIntegral()
                && minutes.bigIntegerValue().signum() > 0
                && minutes.bigIntegerValue().bitLength() < Integer.SIZE;
    }

    public static Venue fromJSON(JsonObject json) {
        return new Venue(0, json.getString(NAME).strip(), transferBuffer(json));
    }

    public static Duration transferBuffer(JsonObject json) {
        return Duration.ofMinutes(json.getJsonNumber(TRANSFER_BUFFER).longValue());
    }

    public Venue withId(long id) {
        return new Venue(id, this.name, this.transferBuffer);
    }

    public Venue withTransferBuffer(Duration transferBuffer) {
        return new Venue(this.id, this.name, transferBuffer);
    }

    public JsonObject toJSON() {
        return Json.createObjectBuilder()
                .add(ID, this.id)
                .add(NAME, this.name)
                .add(TRANSFER_BUFFER, this.transferBuffer.toMinutes())
                .build();
    }
}
