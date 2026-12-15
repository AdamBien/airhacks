package airhacks.agent.deployment;

import airhacks.agent.zcfg.ZCfg;
import jakarta.json.Json;
import jakarta.json.JsonValue;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.bedrockagentcore.BedrockAgentCoreClient;
import software.amazon.awssdk.services.bedrockagentcore.model.InvokeAgentRuntimeRequest;

/// Resolves the coordinates of the deployed agent runtime and invokes it through the
/// AgentCore Runtime data plane.
public interface DeployedAgent {

    Map<String, BedrockAgentCoreClient> CLIENTS = new ConcurrentHashMap<>();

    /// @param sessionId the runtime session id echoed by AgentCore
    /// @param content the raw response body
    record Answer(String sessionId, String content) {
    }

    /// Invokes the agent in a new runtime session created by AgentCore.
    static Answer invoke(String payload) {
        return invoke(null, payload);
    }

    /// Invokes the agent in the given runtime session; AgentCore requires at least 33 characters.
    static Answer invoke(String sessionId, String payload) {
        var arn = requireDeployment();
        var request = InvokeAgentRuntimeRequest.builder()
                .agentRuntimeArn(arn)
                .runtimeSessionId(sessionId)
                .payload(SdkBytes.fromUtf8String(payload))
                .contentType("application/json")
                .build();
        try (var response = client(arn).invokeAgentRuntime(request)) {
            var content = new String(response.readAllBytes(), StandardCharsets.UTF_8);
            return new Answer(response.response().runtimeSessionId(), content);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// Skips the calling test without a deployment. The skip only registers on the test's own
    /// thread: call it directly before invoking from other threads.
    static String requireDeployment() {
        var arn = agentArn();
        assumeTrue(arn.isPresent(),
                "no cdk deployment outputs (../cdk/target/cdk-outputs.json) and agent.arn not configured — deploy first or pass -Dagent.arn");
        return arn.get();
    }

    static BedrockAgentCoreClient client(String agentArn) {
        return CLIENTS.computeIfAbsent(agentArn, arn -> BedrockAgentCoreClient.builder()
                .region(region(arn))
                .build());
    }

    Path CDK_OUTPUTS = Path.of("../cdk/target/cdk-outputs.json");
    String AGENT_ARN_OUTPUT = "AgentRuntimeArn";
    String AGENT_ARN_KEY = "agent.arn";

    /// zcfg (`-Dagent.arn=…`, `./app.properties`, `~/.aws-zsmith-agent-core-runtime-cdk/app.properties`)
    /// overrides the default source: the `cdk-outputs.json` that every `cdk deploy --outputs-file` writes.
    static Optional<String> agentArn() {
        ZCfg.load("aws-zsmith-agent-core-runtime-cdk");
        return Optional.ofNullable(ZCfg.string(AGENT_ARN_KEY))
                .filter(arn -> !arn.isBlank())
                .or(DeployedAgent::arnFromCdkOutputs);
    }

    static Region region(String agentArn) {
        return Region.of(agentArn.split(":")[3]);
    }

    static Optional<String> arnFromCdkOutputs() {
        if (!Files.exists(CDK_OUTPUTS))
            return Optional.empty();
        try (var reader = Json.createReader(Files.newBufferedReader(CDK_OUTPUTS))) {
            return reader.readObject()
                    .values().stream()
                    .map(JsonValue::asJsonObject)
                    .map(outputs -> outputs.getString(AGENT_ARN_OUTPUT, null))
                    .filter(Objects::nonNull)
                    .findFirst();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
