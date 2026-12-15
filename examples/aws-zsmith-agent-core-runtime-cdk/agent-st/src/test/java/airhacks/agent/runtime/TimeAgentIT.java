package airhacks.agent.runtime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.io.StringReader;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import airhacks.agent.deployment.DeployedAgent;
import jakarta.json.Json;
import jakarta.json.JsonObject;

public class TimeAgentIT {

    static final long CLOCK_TOLERANCE_MINUTES = 5;
    static final String RESPONSE_FIELD = "response";
    static final String STATUS_FIELD = "status";
    static final String SUCCESS = "success";
    static final Pattern ISO_INSTANT = Pattern.compile("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(\\.\\d+)?Z");

    @Test
    @DisplayName("R1.1 R1.2 R1.4 — invocation answers with the current UTC instant in ISO-8601")
    void invocationAnswersWithCurrentTime() {
        var content = invoke("""
                {"prompt":"what time is it?"}""");
        assertAnswersWithCurrentTime(content);
    }

    @Test
    @DisplayName("R1.3 — a malformed payload still answers with the time")
    void malformedPayloadStillAnswersWithTime() {
        var content = invoke("""
                {{{ not json at all""");
        assertAnswersWithCurrentTime(content);
    }

    /// The agent answers in zsmith's AgentCore result envelope:
    /// `{"response": "<model prose containing the instant>", "status": "success"}`.
    static void assertAnswersWithCurrentTime(String content) {
        var envelope = jsonObject(content);
        IO.println(envelope);
        assertThat(envelope.getString(STATUS_FIELD)).as(content).isEqualTo(SUCCESS);
        var instant = ISO_INSTANT.matcher(envelope.getString(RESPONSE_FIELD));
        assertThat(instant.find()).as("ISO-8601 UTC instant in: %s", content).isTrue();
        assertThat(Instant.parse(instant.group()))
                .isCloseTo(Instant.now(), within(CLOCK_TOLERANCE_MINUTES, ChronoUnit.MINUTES));
    }

    static JsonObject jsonObject(String content) {
        try (var reader = Json.createReader(new StringReader(content))) {
            return reader.readObject();
        }
    }

    static String invoke(String payload) {
        return DeployedAgent.invoke(payload).content();
    }
}
