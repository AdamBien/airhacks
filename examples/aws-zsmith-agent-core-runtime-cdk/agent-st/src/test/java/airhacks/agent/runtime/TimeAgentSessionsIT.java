package airhacks.agent.runtime;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import airhacks.agent.deployment.DeployedAgent;

/// Two runtime sessions against the same deployed agent: each is addressed by its own
/// `runtimeSessionId`, served concurrently, and answered independently.
public class TimeAgentSessionsIT {

    static final String PAYLOAD = """
            {"prompt":"what time is it?"}""";

    @Test
    @DisplayName("R1.1 R1.4 — two concurrent sessions each answer with the current UTC instant under their own session id")
    void twoSessionsAnswerIndependently() {
        DeployedAgent.requireDeployment();
        var firstSession = newSessionId();
        var secondSession = newSessionId();

        var first = CompletableFuture.supplyAsync(() -> DeployedAgent.invoke(firstSession, PAYLOAD));
        var second = CompletableFuture.supplyAsync(() -> DeployedAgent.invoke(secondSession, PAYLOAD));
        var firstAnswer = first.join();
        var secondAnswer = second.join();

        assertThat(firstAnswer.sessionId()).isEqualTo(firstSession);
        assertThat(secondAnswer.sessionId()).isEqualTo(secondSession);
        TimeAgentIT.assertAnswersWithCurrentTime(firstAnswer.content());
        TimeAgentIT.assertAnswersWithCurrentTime(secondAnswer.content());
    }

    /// AgentCore requires at least 33 characters; a UUID has 36.
    static String newSessionId() {
        return UUID.randomUUID().toString();
    }
}
