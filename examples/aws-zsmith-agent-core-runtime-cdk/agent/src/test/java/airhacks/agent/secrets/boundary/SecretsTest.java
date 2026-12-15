package airhacks.agent.secrets.boundary;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class SecretsTest {

    @ParameterizedTest(name = "R1.3 — no secret parameter named ({0}) leaves the configuration untouched")
    @NullSource
    @ValueSource(strings = {"", " "})
    void missingParameterLeavesConfigurationUntouched(String parameterArn) {
        var before = System.getProperty(Secrets.API_KEY_PROPERTY);
        Secrets.provideApiKey(parameterArn);
        assertThat(System.getProperty(Secrets.API_KEY_PROPERTY)).isEqualTo(before);
    }
}
