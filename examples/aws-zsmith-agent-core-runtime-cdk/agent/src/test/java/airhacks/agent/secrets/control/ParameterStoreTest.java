package airhacks.agent.secrets.control;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.regions.Region;

class ParameterStoreTest {

    @Test
    @DisplayName("R1.4 — the region is taken from the parameter's ARN")
    void regionOfParameterArn() {
        var region = ParameterStore.region("arn:aws:ssm:eu-central-1:123456789012:parameter/timeagent/bedrock.api.key");
        assertThat(region).isEqualTo(Region.EU_CENTRAL_1);
    }
}
