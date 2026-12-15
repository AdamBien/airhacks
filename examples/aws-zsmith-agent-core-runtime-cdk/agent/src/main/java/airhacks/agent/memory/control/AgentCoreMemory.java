package airhacks.agent.memory.control;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.bedrockagentcore.BedrockAgentCoreClient;
import software.amazon.awssdk.services.bedrockagentcore.model.Content;
import software.amazon.awssdk.services.bedrockagentcore.model.Conversational;
import software.amazon.awssdk.services.bedrockagentcore.model.Event;
import software.amazon.awssdk.services.bedrockagentcore.model.PayloadType;
import software.amazon.awssdk.services.bedrockagentcore.model.Role;

/// Facts as short-term events of one [AgentCore Memory](https://docs.aws.amazon.com/bedrock-agentcore/latest/devguide/memory.html),
/// addressed by ARN. All facts live under a single actor and memory session, independent of the runtime session.
public record AgentCoreMemory(BedrockAgentCoreClient client, String memoryId) {

    static final int REGION_INDEX = 3;
    static final String ID_PREFIX = "memory/";
    static final String ACTOR = "timeagent";
    static final String SESSION = "remembered-facts";

    public static AgentCoreMemory of(String memoryArn) {
        var client = BedrockAgentCoreClient.builder()
                .region(region(memoryArn))
                .build();
        return new AgentCoreMemory(client, memoryId(memoryArn));
    }

    /// `arn:aws:bedrock-agentcore:<region>:<account>:memory/<memory-id>`
    static Region region(String memoryArn) {
        return Region.of(memoryArn.split(":")[REGION_INDEX]);
    }

    static String memoryId(String memoryArn) {
        return memoryArn.substring(memoryArn.indexOf(ID_PREFIX) + ID_PREFIX.length());
    }

    public void remember(String fact) {
        var payload = PayloadType.fromConversational(Conversational.builder()
                .role(Role.USER)
                .content(Content.fromText(fact))
                .build());
        this.client.createEvent(request -> request
                .memoryId(this.memoryId)
                .actorId(ACTOR)
                .sessionId(SESSION)
                .eventTimestamp(Instant.now())
                .payload(payload));
    }

    /// All remembered facts, oldest first.
    public List<String> facts() {
        return this.client.listEventsPaginator(request -> request
                        .memoryId(this.memoryId)
                        .actorId(ACTOR)
                        .sessionId(SESSION)
                        .includePayloads(true))
                .events().stream()
                .sorted(Comparator.comparing(Event::eventTimestamp))
                .flatMap(event -> event.payload().stream())
                .map(PayloadType::conversational)
                .filter(Objects::nonNull)
                .map(conversational -> conversational.content().text())
                .toList();
    }
}
