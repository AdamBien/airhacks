package airhacks.timeagent.agentcore.boundary;

import static airhacks.timeagent.agentcore.Requirement.Rn.R1_1;
import static airhacks.timeagent.agentcore.Requirement.Rn.R1_2;
import static airhacks.timeagent.agentcore.Requirement.Rn.R1_3;
import static airhacks.timeagent.agentcore.Requirement.Rn.R1_4;
import static airhacks.timeagent.agentcore.Requirement.Rn.R1_5;
import static airhacks.timeagent.agentcore.Requirement.Rn.R1_6;
import static airhacks.timeagent.agentcore.Requirement.Rn.R1_7;
import static airhacks.timeagent.agentcore.Requirement.Rn.R1_8;
import static airhacks.timeagent.agentcore.Requirement.Rn.R1_9;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.BooleanSupplier;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import airhacks.timeagent.agentcore.Requirement;
import airhacks.timeagent.agentcore.control.ApiKeys;
import airhacks.timeagent.agentcore.control.Memories;
import airhacks.timeagent.agentcore.control.VendedLogs;
import software.amazon.awscdk.App;
import software.amazon.awscdk.StackProps;

public class AgentCoreStackTest {

    static final ObjectMapper JSON = new ObjectMapper();
    static final String RUNTIME_TYPE = "AWS::BedrockAgentCore::Runtime";
    static final String MEMORY_TYPE = "AWS::BedrockAgentCore::Memory";

    static JsonNode template;
    static String assetManifest;

    @BeforeAll
    static void synthesize() throws IOException {
        var app = new App();
        var stack = new AgentCoreStack(app, "test", StackProps.builder().build());
        var assembly = app.synth();
        var artifact = assembly.getStackArtifact(stack.getArtifactId());
        template = JSON.valueToTree(artifact.getTemplate());
        assetManifest = Files.readString(Path.of(assembly.getDirectory(), stack.getArtifactId() + ".assets.json"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provisionRuntimeCases")
    void provisionRuntime(Requirement.Rn requirement, BooleanSupplier satisfied) {
        assertThat(satisfied.getAsBoolean())
                .as("%s — %s", requirement, requirement.statement())
                .isTrue();
    }

    static Stream<Arguments> provisionRuntimeCases() {
        return Stream.of(
                Arguments.of(R1_1, (BooleanSupplier) AgentCoreStackTest::declaresRuntimeWithContainerImage),
                Arguments.of(R1_2, (BooleanSupplier) AgentCoreStackTest::targetsArm64),
                Arguments.of(R1_3, (BooleanSupplier) AgentCoreStackTest::runsUnderExecutionRole),
                Arguments.of(R1_4, (BooleanSupplier) AgentCoreStackTest::exposesRuntimeIdentityOutput),
                Arguments.of(R1_5, (BooleanSupplier) AgentCoreStackTest::grantsAndAnnouncesApiKeyParameter),
                Arguments.of(R1_6, (BooleanSupplier) AgentCoreStackTest::deliversTraces),
                Arguments.of(R1_7, (BooleanSupplier) AgentCoreStackTest::deliversLogsToOwnedLogGroup),
                Arguments.of(R1_8, (BooleanSupplier) AgentCoreStackTest::provisionsMemoryWithRetention),
                Arguments.of(R1_9, (BooleanSupplier) AgentCoreStackTest::grantsAndAnnouncesMemory));
    }

    static JsonNode runtimeResource() {
        var resources = template.get("Resources");
        return resources.valueStream()
                .filter(AgentCoreStackTest::isAgentRuntime)
                .findFirst()
                .orElse(JSON.missingNode());
    }

    static boolean isAgentRuntime(JsonNode resource) {
        return RUNTIME_TYPE.equals(resource.path("Type").asText());
    }

    static Stream<JsonNode> resourcesOfType(String type) {
        return template.get("Resources").valueStream()
                .filter(resource -> type.equals(resource.path("Type").asText()));
    }

    static boolean deliversFromRuntime(String logType) {
        return resourcesOfType("AWS::Logs::DeliverySource")
                .map(source -> source.path("Properties"))
                .filter(source -> logType.equals(source.path("LogType").asText()))
                .anyMatch(source -> source.path("ResourceArn").toString().contains("AgentRuntimeArn"));
    }

    static boolean declaresRuntimeWithContainerImage() {
        var containerUri = runtimeResource().at("/Properties/AgentRuntimeArtifact/ContainerConfiguration/ContainerUri");
        return !containerUri.isMissingNode();
    }

    static boolean targetsArm64() {
        return assetManifest.contains("linux/arm64");
    }

    static boolean runsUnderExecutionRole() {
        var roleArn = runtimeResource().at("/Properties/RoleArn");
        var assumedByAgentCore = template.get("Resources").toString().contains("bedrock-agentcore.amazonaws.com");
        return roleArn.toString().contains("Fn::GetAtt") && assumedByAgentCore;
    }

    static boolean exposesRuntimeIdentityOutput() {
        return template.path("Outputs").toString().contains("AgentRuntimeArn");
    }

    static boolean grantsAndAnnouncesApiKeyParameter() {
        var parameterName = ApiKeys.parameterName("test").substring(1);
        var announced = runtimeResource()
                .at("/Properties/EnvironmentVariables/" + ApiKeys.PARAMETER_VARIABLE)
                .toString()
                .contains(parameterName);
        var granted = template.get("Resources").valueStream()
                .filter(resource -> "AWS::IAM::Policy".equals(resource.path("Type").asText()))
                .map(JsonNode::toString)
                .anyMatch(policy -> policy.contains("ssm:GetParameter") && policy.contains(parameterName));
        return announced && granted;
    }

    static boolean deliversTraces() {
        var toTracingService = resourcesOfType("AWS::Logs::DeliveryDestination")
                .anyMatch(destination -> "XRAY".equals(destination.at("/Properties/DeliveryDestinationType").asText()));
        return deliversFromRuntime("TRACES") && toTracingService;
    }

    static boolean deliversLogsToOwnedLogGroup() {
        var logGroupName = VendedLogs.logGroupName("test");
        var ownsLogGroup = resourcesOfType("AWS::Logs::LogGroup")
                .anyMatch(logGroup -> logGroupName.equals(logGroup.at("/Properties/LogGroupName").asText()));
        var toLogGroup = resourcesOfType("AWS::Logs::DeliveryDestination")
                .anyMatch(destination -> destination.at("/Properties/DestinationResourceArn").toString().contains("Fn::GetAtt"));
        return ownsLogGroup && toLogGroup
                && deliversFromRuntime("APPLICATION_LOGS")
                && deliversFromRuntime("USAGE_LOGS");
    }

    static boolean provisionsMemoryWithRetention() {
        return resourcesOfType(MEMORY_TYPE)
                .anyMatch(memory -> memory.at("/Properties/EventExpiryDuration").asInt() == Memories.EVENT_RETENTION_DAYS);
    }

    static boolean grantsAndAnnouncesMemory() {
        var announced = runtimeResource()
                .at("/Properties/EnvironmentVariables/" + Memories.ARN_VARIABLE)
                .toString()
                .contains("MemoryArn");
        var policies = resourcesOfType("AWS::IAM::Policy")
                .map(JsonNode::toString)
                .filter(policy -> policy.contains("MemoryArn"))
                .toList();
        var writes = policies.stream().anyMatch(policy -> policy.contains("bedrock-agentcore:CreateEvent"));
        var reads = policies.stream().anyMatch(policy -> policy.contains("bedrock-agentcore:ListEvents"));
        return announced && writes && reads;
    }
}
