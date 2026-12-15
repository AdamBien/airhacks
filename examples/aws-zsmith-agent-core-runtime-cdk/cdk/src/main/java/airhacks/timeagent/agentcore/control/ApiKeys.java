package airhacks.timeagent.agentcore.control;

import software.amazon.awscdk.services.ssm.IStringParameter;
import software.amazon.awscdk.services.ssm.SecureStringParameterAttributes;
import software.amazon.awscdk.services.ssm.StringParameter;
import software.constructs.Construct;

/// The LLM API key is a SecureString created outside of the stack (CloudFormation cannot create one):
/// `/<appName>/bedrock.api.key`. The runtime only learns the parameter's ARN and reads the value at startup.
public interface ApiKeys {

    /// The environment variable that tells the agent where to find the API key.
    String PARAMETER_VARIABLE = "BEDROCK_API_KEY_PARAMETER";

    static IStringParameter parameter(Construct scope, String appName) {
        var attributes = SecureStringParameterAttributes.builder()
                .parameterName(parameterName(appName))
                .build();
        return StringParameter.fromSecureStringParameterAttributes(scope, "BedrockApiKey", attributes);
    }

    static String parameterName(String appName) {
        return "/%s/bedrock.api.key".formatted(appName);
    }
}
