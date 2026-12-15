package airhacks.timeagent.agentcore.control;

import java.util.List;
import java.util.Map;
import software.amazon.awscdk.Stack;
import software.amazon.awscdk.services.bedrockagentcore.AgentRuntimeArtifact;
import software.amazon.awscdk.services.bedrockagentcore.LoggingConfig;
import software.amazon.awscdk.services.bedrockagentcore.ProtocolType;
import software.amazon.awscdk.services.bedrockagentcore.Runtime;
import software.amazon.awscdk.services.bedrockagentcore.RuntimeNetworkConfiguration;
import software.amazon.awscdk.services.bedrockagentcore.RuntimeProps;
import software.amazon.awscdk.services.ecr.assets.DockerImageAssetOptions;
import software.amazon.awscdk.services.ecr.assets.Platform;
import software.constructs.Construct;

public interface Runtimes {

    String AGENT_CONTEXT_DIRECTORY = "../agent";

    static Runtime timeAgent(Construct scope, String appName, Map<String, String> environment,
            List<LoggingConfig> loggingConfigs) {
        return new Runtime(scope, "TimeAgentRuntime", RuntimeProps.builder()
                .runtimeName(appName)
                .agentRuntimeArtifact(agentImage())
                .networkConfiguration(RuntimeNetworkConfiguration.usingPublicNetwork())
                .protocolConfiguration(ProtocolType.HTTP)
                .environmentVariables(environment)
                .tracingEnabled(true)
                .loggingConfigs(loggingConfigs)
                .build());
    }

    /// Packaged as a [CDK container image asset](https://docs.aws.amazon.com/cdk/v2/guide/build-containers.html):
    /// the image is built from the agent module's Dockerfile during deployment and pushed to the bootstrap ECR repository.
    static AgentRuntimeArtifact agentImage() {
        var arm64 = DockerImageAssetOptions.builder()
                .platform(Platform.LINUX_ARM64)
                .build();
        return AgentRuntimeArtifact.fromAsset(AGENT_CONTEXT_DIRECTORY, arm64);
    }

    /// The [InvokeAgentRuntime](https://docs.aws.amazon.com/bedrock-agentcore/latest/APIReference/API_InvokeAgentRuntime.html)
    /// data-plane endpoint; the runtime ARN is URL-encoded into the path. Requests require SigV4 auth.
    static String invocationUri(Runtime runtime) {
        var stack = Stack.of(runtime);
        var encodedRuntimeArn = "arn%3Aaws%3Abedrock-agentcore%3A" + stack.getRegion() + "%3A" + stack.getAccount()
                + "%3Aruntime%2F" + runtime.getAgentRuntimeId();
        return "https://bedrock-agentcore." + stack.getRegion() + ".amazonaws.com/runtimes/"
                + encodedRuntimeArn + "/invocations?qualifier=DEFAULT";
    }
}
