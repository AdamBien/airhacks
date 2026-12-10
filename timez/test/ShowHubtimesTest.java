import static airhacks.hubtime.Requirement.Rn.*;

import airhacks.hubtime.Requirement;
import airhacks.hubtime.boundary.Hubtimes;

static final String NOON_UTC = "2026-12-10T12:00:00Z";
static final String EVENING_UTC = "2026-12-10T20:00:00Z";
static final List<String> HUBS = List.of("San Francisco", "New York", "São Paulo", "London", "Frankfurt",
        "Dubai", "Mumbai", "Singapore", "Tokyo", "Sydney");

record Case(Requirement.Rn req, Supplier<List<String>> act, Object expected, Function<List<String>, Object> actual) {}

void main() {
    var cases = List.of(
        new Case(R1_1, () -> listing("Europe/Berlin", NOON_UTC), 10, lines -> hubLines(lines).size()),
        new Case(R1_2, () -> listing("Europe/Berlin", NOON_UTC), List.of("Mumbai", "17:30"),
                lines -> hubLine(lines, "Mumbai").subList(0, 2)),
        new Case(R1_3, () -> listing("Europe/Berlin", NOON_UTC), List.of("04:00", "23:00"),
                lines -> List.of(hubLine(lines, "San Francisco").get(1), hubLine(lines, "Sydney").get(1))),
        new Case(R1_4, () -> listing("Europe/Berlin", NOON_UTC), List.of("+4:30", "-6:00", "+0:00"),
                lines -> List.of(hubLine(lines, "Mumbai").get(2), hubLine(lines, "New York").get(2), hubLine(lines, "Frankfurt").get(2))),
        new Case(R1_5, () -> listing("Europe/Berlin", EVENING_UTC),
                List.of(List.of("Tokyo", "05:00", "+8:00", "+1d"), List.of("Frankfurt", "21:00", "+0:00")),
                lines -> List.of(hubLine(lines, "Tokyo"), hubLine(lines, "Frankfurt"))),
        new Case(R1_6, () -> listing("Asia/Tokyo", EVENING_UTC), List.of("New York", "15:00", "-14:00", "-1d"),
                lines -> hubLine(lines, "New York")),
        new Case(R1_7, () -> listing("Europe/Berlin", NOON_UTC), HUBS,
                lines -> hubLines(lines).stream().map(List::getFirst).toList()),
        new Case(R1_8, () -> listing("Europe/Berlin", NOON_UTC), List.of("Europe/Berlin", "13:00"),
                lines -> fields(lines.getFirst())),
        new Case(R1_9, () -> systemListing("Asia/Tokyo"), "Asia/Tokyo",
                lines -> fields(lines.getFirst()).getFirst()),
        new Case(R1_10, () -> rejection("tomorrow", "15:00"), List.of(true, true),
                lines -> List.of(lines.getFirst().contains("tomorrow"), lines.getFirst().contains("15:00")))
    );
    for (var c : cases) {
        var actual = c.actual().apply(c.act().get());
        assert c.expected().equals(actual)
            : "%s — %s — expected %s but was %s".formatted(c.req(), c.req().statement(), c.expected(), actual);
    }
}

List<String> listing(String zone, String instant) {
    var clock = Clock.fixed(Instant.parse(instant), ZoneId.of(zone));
    return Hubtimes.showHubtimes(List.of(), clock).lines().toList();
}

List<String> systemListing(String zone) {
    try {
        var process = new ProcessBuilder("java", "-Duser.timezone=" + zone, "-cp",
                System.getProperty("java.class.path"), "airhacks.App").start();
        var lines = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8).lines().toList();
        var exit = process.waitFor();
        assert exit == 0 : "expected exit code 0 but was " + exit;
        return lines;
    } catch (IOException | InterruptedException e) {
        throw new IllegalStateException("cannot run the application", e);
    }
}

List<String> rejection(String... input) {
    try {
        Hubtimes.showHubtimes(List.of(input), Clock.systemUTC());
        throw new AssertionError("expected rejection of " + List.of(input));
    } catch (IllegalArgumentException rejection) {
        return List.of(rejection.getMessage());
    }
}

List<String> fields(String line) {
    return List.of(line.strip().split(" {2,}"));
}

List<List<String>> hubLines(List<String> lines) {
    return lines.stream().skip(1).map(this::fields).toList();
}

List<String> hubLine(List<String> lines, String hub) {
    return hubLines(lines).stream().filter(fields -> fields.getFirst().equals(hub)).findFirst().orElseThrow();
}
