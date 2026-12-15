package airhacks.qmp.tools.control;

import java.time.Clock;
import java.time.ZonedDateTime;
import dev.langchain4j.agent.tool.Tool;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CurrentTime {

    Clock clock = Clock.systemDefaultZone();

    @Tool(name = "get-current-time", value = "returns the current date and time with the time zone")
    public String currentTime() {
        return ZonedDateTime.now(this.clock).toString();
    }
}
