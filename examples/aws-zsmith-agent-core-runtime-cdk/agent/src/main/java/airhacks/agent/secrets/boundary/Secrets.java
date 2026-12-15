package airhacks.agent.secrets.boundary;

import static airhacks.agent.secrets.Requirement.Rn.R1_1;
import static airhacks.agent.secrets.Requirement.Rn.R1_2;
import static airhacks.agent.secrets.Requirement.Rn.R1_3;
import static airhacks.agent.secrets.Requirement.Rn.R1_4;
import airhacks.agent.secrets.Requirement;
import airhacks.agent.secrets.control.ParameterStore;
import java.util.Optional;

public interface Secrets {

    /// Set by the deployment to the ARN of the SecureString parameter holding the API key.
    String API_KEY_PARAMETER_VARIABLE = "BEDROCK_API_KEY_PARAMETER";
    /// zsmith's Bedrock provider reads the key from its configuration; system properties are its highest-priority source.
    String API_KEY_PROPERTY = "bedrock.api.key";

    @Requirement({R1_1, R1_2, R1_3, R1_4})
    static void provideApiKey() {
        provideApiKey(System.getenv(API_KEY_PARAMETER_VARIABLE));
    }

    static void provideApiKey(String parameterArn) {
        Optional.ofNullable(parameterArn)
                .filter(arn -> !arn.isBlank())
                .map(ParameterStore::secret)
                .ifPresent(apiKey -> System.setProperty(API_KEY_PROPERTY, apiKey));
    }
}
