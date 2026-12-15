package airhacks.agent.runtime;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import airhacks.agent.deployment.DeployedAgent;

/// A fact remembered in one runtime session is recalled in another one: the fact lives in the
/// deployment's AgentCore Memory, not in the session's conversation.
public class TimeAgentMemoryIT {

    @Test
    @DisplayName("R3.1 R3.2 R3.3 — a fact remembered in one session is recalled in a later session")
    void factRememberedInOneSessionIsRecalledInAnother() {
        var codeword = "duke-" + UUID.randomUUID().toString().substring(0, 8);
        var project = "project-" + UUID.randomUUID().toString().substring(0, 8);

        var remembered = DeployedAgent.invoke(newSessionId(), prompt(
                "Remember that the codeword of %s is %s.".formatted(project, codeword)));
        var recalled = DeployedAgent.invoke(newSessionId(), prompt(
                "What is the codeword of %s?".formatted(project)));

        TimeAgentIT.assertAnswersWithCurrentTime(remembered.content());
        TimeAgentIT.assertAnswersWithCurrentTime(recalled.content());
        assertThat(recalled.content()).contains(codeword);
    }

    static String prompt(String text) {
        return """
                {"prompt":"%s"}""".formatted(text);
    }

    /// AgentCore requires at least 33 characters; a UUID has 36.
    static String newSessionId() {
        return UUID.randomUUID().toString();
    }
}
