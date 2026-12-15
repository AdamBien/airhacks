package airhacks.agent.runtime.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import airhacks.zsmith.json.JSONObject;
import airhacks.zsmith.tools.boundary.Tool;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class UtcTimeToolTest {

    @Test
    @DisplayName("R1.2 — the tool is announced as utc_time")
    void toolName() {
        var tool = Tool.of(UtcTimeTool.class);
        assertThat(tool.toolName()).isEqualTo("utc_time");
    }

    @Test
    @DisplayName("R1.1 R1.4 — the tool returns the current UTC instant in ISO-8601")
    void currentUtcInstant() {
        var told = Tool.of(UtcTimeTool.class).execute(new JSONObject());
        assertThat(told).endsWith("Z");
        assertThat(Instant.parse(told)).isCloseTo(Instant.now(), within(5, ChronoUnit.SECONDS));
    }
}
