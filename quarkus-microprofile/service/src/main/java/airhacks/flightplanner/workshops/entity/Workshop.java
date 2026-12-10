package airhacks.flightplanner.workshops.entity;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import jakarta.json.Json;
import jakarta.json.JsonNumber;
import jakarta.json.JsonObject;
import jakarta.json.JsonString;

public record Workshop(long id, LocalDate date, long venueId, LocalTime end) {

    public static final LocalTime START = LocalTime.of(10, 0);
    static final LocalTime DEFAULT_END = LocalTime.of(18, 0);
    static final Set<LocalTime> ENDS = Set.of(DEFAULT_END, LocalTime.of(20, 0));
    static final String ID = "id";
    static final String DATE = "date";
    static final String VENUE = "venue";
    static final String START_KEY = "start";
    static final String END = "end";
    static final String IS_MISSING = " is missing";
    static final String IS_INVALID = " is invalid";

    public static List<String> violations(JsonObject json, LocalDate today) {
        return Stream.of(dateViolation(json, today), venueViolation(json), endViolation(json))
                .flatMap(Optional::stream)
                .toList();
    }

    static Optional<String> dateViolation(JsonObject json, LocalDate today) {
        if (isMissing(json, DATE)) {
            return Optional.of(DATE + IS_MISSING);
        }
        if (date(json).filter(today::isBefore).isEmpty()) {
            return Optional.of(DATE + IS_INVALID);
        }
        return Optional.empty();
    }

    static Optional<String> venueViolation(JsonObject json) {
        if (isMissing(json, VENUE)) {
            return Optional.of(VENUE + IS_MISSING);
        }
        if (!(json.get(VENUE) instanceof JsonNumber venue && venue.isIntegral())) {
            return Optional.of(VENUE + IS_INVALID);
        }
        return Optional.empty();
    }

    static Optional<String> endViolation(JsonObject json) {
        if (isMissing(json, END) || end(json).filter(ENDS::contains).isPresent()) {
            return Optional.empty();
        }
        return Optional.of(END + IS_INVALID);
    }

    static boolean isMissing(JsonObject json, String part) {
        return !json.containsKey(part) || json.isNull(part);
    }

    static Optional<LocalDate> date(JsonObject json) {
        try {
            return text(json, DATE).map(LocalDate::parse);
        } catch (DateTimeException _) {
            return Optional.empty();
        }
    }

    static Optional<LocalTime> end(JsonObject json) {
        try {
            return text(json, END).map(LocalTime::parse);
        } catch (DateTimeException _) {
            return Optional.empty();
        }
    }

    static Optional<String> text(JsonObject json, String part) {
        return json.get(part) instanceof JsonString text ? Optional.of(text.getString()) : Optional.empty();
    }

    public static Workshop fromJSON(JsonObject json) {
        return new Workshop(0,
                date(json).orElseThrow(),
                json.getJsonNumber(VENUE).longValue(),
                end(json).orElse(DEFAULT_END));
    }

    public Workshop withId(long id) {
        return new Workshop(id, this.date, this.venueId, this.end);
    }

    public boolean isOn(LocalDate date) {
        return this.date.equals(date);
    }

    public boolean isUpcoming(LocalDate today) {
        return !this.date.isBefore(today);
    }

    public JsonObject toJSON(Venue venue) {
        return Json.createObjectBuilder()
                .add(ID, this.id)
                .add(DATE, this.date.toString())
                .add(START_KEY, START.toString())
                .add(END, this.end.toString())
                .add(VENUE, venue.toJSON())
                .build();
    }
}
