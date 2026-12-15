package airhacks.qmp.tools.control;

import static org.junit.jupiter.api.Assertions.assertEquals;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;

class CurrentTimeTest {

    @Test
    void theDateAndTimeCarryTheZone() {
        var cut = new CurrentTime();
        cut.clock = Clock.fixed(Instant.parse("2026-12-13T09:15:30Z"), ZoneId.of("Europe/Berlin"));
        assertEquals("2026-12-13T10:15:30+01:00[Europe/Berlin]", cut.currentTime());
    }
}
