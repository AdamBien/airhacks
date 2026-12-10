package airhacks.hubtime.entity;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public enum Hub {

    SAN_FRANCISCO("San Francisco", "America/Los_Angeles"),
    NEW_YORK("New York", "America/New_York"),
    SAO_PAULO("São Paulo", "America/Sao_Paulo"),
    LONDON("London", "Europe/London"),
    FRANKFURT("Frankfurt", "Europe/Berlin"),
    DUBAI("Dubai", "Asia/Dubai"),
    MUMBAI("Mumbai", "Asia/Kolkata"),
    SINGAPORE("Singapore", "Asia/Singapore"),
    TOKYO("Tokyo", "Asia/Tokyo"),
    SYDNEY("Sydney", "Australia/Sydney");

    public static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    String displayName;
    ZoneId zone;

    Hub(String displayName, String zone) {
        this.displayName = displayName;
        this.zone = ZoneId.of(zone);
    }

    public ZoneOffset offsetAt(Instant instant) {
        return this.zone.getRules().getOffset(instant);
    }

    public String line(ZonedDateTime userTime) {
        var hubTime = userTime.withZoneSameInstant(this.zone);
        return "%-15s%s  %6s  %s".formatted(
                this.displayName,
                hubTime.format(TIME),
                difference(userTime, hubTime),
                dayShift(userTime, hubTime))
                .stripTrailing();
    }

    static String difference(ZonedDateTime userTime, ZonedDateTime hubTime) {
        var seconds = hubTime.getOffset().getTotalSeconds() - userTime.getOffset().getTotalSeconds();
        var duration = Duration.ofSeconds(Math.abs(seconds));
        return "%s%d:%02d".formatted(seconds < 0 ? "-" : "+", duration.toHours(), duration.toMinutesPart());
    }

    static String dayShift(ZonedDateTime userTime, ZonedDateTime hubTime) {
        var days = hubTime.toLocalDate().compareTo(userTime.toLocalDate());
        if (days == 0)
            return "";
        return days > 0 ? "+1d" : "-1d";
    }
}
