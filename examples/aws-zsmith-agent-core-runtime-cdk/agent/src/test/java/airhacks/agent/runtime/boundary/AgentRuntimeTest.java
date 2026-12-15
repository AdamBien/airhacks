package airhacks.agent.runtime.boundary;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AgentRuntimeTest {

    @Test
    @DisplayName("R2.1 — a health check reports healthy")
    void healthCheckReportsHealthy() throws IOException, InterruptedException {
        var port = freePort();
        AgentRuntime.serve(port);
        var ping = HttpRequest.newBuilder(URI.create("http://localhost:%d/ping".formatted(port))).build();
        try (var client = HttpClient.newHttpClient()) {
            var response = client.send(ping, BodyHandlers.ofString());
            assertThat(response.statusCode()).isEqualTo(200);
            assertThat(response.body()).contains("Healthy");
        }
    }

    static int freePort() throws IOException {
        try (var socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }
}
