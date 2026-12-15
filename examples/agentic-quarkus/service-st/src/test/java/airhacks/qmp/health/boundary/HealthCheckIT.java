package airhacks.qmp.health.boundary;

import static org.assertj.core.api.Assertions.assertThat;

import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;

@QuarkusTest
class HealthCheckIT {

    @Inject
    @RestClient
    HealthClient client;

    @Test
    @DisplayName("R1.1 — liveness returns up")
    void livenessReturnsUp() {
        try (var response = this.client.liveness()) {
            assertThat(response.getStatus()).isEqualTo(200);
        }
    }

    @Test
    @DisplayName("R2.1 — readiness returns up")
    void readinessReturnsUp() {
        try (var response = this.client.readiness()) {
            assertThat(response.getStatus()).isEqualTo(200);
        }
    }
}
