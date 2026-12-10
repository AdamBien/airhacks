package airhacks.hubtime.control;

import java.time.ZonedDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import airhacks.hubtime.entity.Hub;

public interface Listing {

    static List<String> lines(ZonedDateTime userTime) {
        var hubLines = Stream.of(Hub.values())
                .sorted(Comparator.comparing(hub -> hub.offsetAt(userTime.toInstant()).getTotalSeconds()))
                .map(hub -> hub.line(userTime));
        return Stream.concat(Stream.of(referenceLine(userTime)), hubLines).toList();
    }

    static String referenceLine(ZonedDateTime userTime) {
        return "%s  %s".formatted(userTime.getZone().getId(), userTime.format(Hub.TIME));
    }
}
