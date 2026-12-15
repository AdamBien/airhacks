package airhacks.qmp.agent.boundary;

import static org.assertj.core.api.Assertions.assertThat;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.Test;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;

/// Covers only what needs no language model; answers are covered by the service's own tests.
@QuarkusTest
class AgentResourceIT {

    @Inject
    @RestClient
    AgentResourceClient client;

    @Test
    void aBlankQuestionIsRejectedNamingTheQuestion() {
        try (var response = this.client.askQuestion("   ")) {
            assertThat(response.getStatus()).isEqualTo(400);
            assertThat(response.readEntity(String.class)).isEqualTo("the question is missing or blank");
        }
    }

    @Test
    void goodQuestion() {
        try (var response = this.client.askQuestion("2 *2")) {
            assertThat(response.getStatus()).isEqualTo(200);
            var result = response.readEntity(String.class);
            IO.println(result);
        }
    }
}
