package airhacks.agentcorememory;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import airhacks.zsmith.tools.boundary.Tool;
import software.amazon.awssdk.services.bedrockagentcore.BedrockAgentCoreClient;
import software.amazon.awssdk.services.bedrockagentcore.model.Content;
import software.amazon.awssdk.services.bedrockagentcore.model.Conversational;
import software.amazon.awssdk.services.bedrockagentcore.model.MemoryRecordSummary;
import software.amazon.awssdk.services.bedrockagentcore.model.PayloadType;
import software.amazon.awssdk.services.bedrockagentcore.model.Role;
import software.amazon.awssdk.services.bedrockagentcore.model.SearchCriteria;

/// AgentCore Memory as two zsmith tools. The AWS SDK finds the region and the credentials
/// on its own — inside AgentCore Runtime those of the execution role — and signs the calls.
///
/// - `search_agentcore_memory` reads the long-term records AgentCore extracted from events
/// - `remember_in_agentcore` writes an event; AgentCore extracts from it in the background,
///   so what is remembered becomes searchable with a delay, not at once
///
/// The session an event is filed under is one id per process: inside AgentCore Runtime a
/// process serves one session, and a tool is not told which session calls it.
public record AgentCoreMemory(BedrockAgentCoreClient client, String memoryId, String namespace, String actorId,
        String sessionId) {

    static final int TOP_K = 5;

    enum Search { query }

    enum Remember { statement }

    /// `AGENTCORE_MEMORY_ID` is required. `AGENTCORE_MEMORY_NAMESPACE` has to match a
    /// namespace of the memory's strategies and defaults to `/`; `AGENTCORE_ACTOR_ID`
    /// defaults to the agent name.
    public static AgentCoreMemory fromEnvironment(String agentName) {
        var memoryId = System.getenv("AGENTCORE_MEMORY_ID");
        if (memoryId == null || memoryId.isBlank()) {
            throw new IllegalStateException("set AGENTCORE_MEMORY_ID to the id of an AgentCore Memory");
        }
        return new AgentCoreMemory(BedrockAgentCoreClient.create(), memoryId,
                environment("AGENTCORE_MEMORY_NAMESPACE", "/"),
                environment("AGENTCORE_ACTOR_ID", agentName),
                UUID.randomUUID().toString());
    }

    static String environment(String name, String fallback) {
        var value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }

    public List<Tool> tools() {
        return List.of(
                Tool.of("search_agentcore_memory",
                        "Searches the long-term memory for facts, preferences and summaries from earlier sessions. "
                                + "Use it before answering a question earlier sessions could bear on.",
                        Tool.schema(Tool.Prop.string(Search.query, "What to look for, in natural language")),
                        input -> search(input.getString(Search.query.name()))),
                Tool.of("remember_in_agentcore",
                        "Stores a durable fact or user preference in the long-term memory for later sessions. "
                                + "It becomes searchable after a delay.",
                        Tool.schema(Tool.Prop.string(Remember.statement, "The fact to remember, as one statement")),
                        input -> remember(input.getString(Remember.statement.name()))));
    }

    String search(String query) {
        var criteria = SearchCriteria.builder().searchQuery(query).topK(TOP_K).build();
        var response = this.client.retrieveMemoryRecords(request -> request
                .memoryId(this.memoryId)
                .namespace(this.namespace)
                .searchCriteria(criteria));
        if (!response.hasMemoryRecordSummaries() || response.memoryRecordSummaries().isEmpty()) {
            return "No memory found for: " + query;
        }
        return response.memoryRecordSummaries().stream()
                .map(AgentCoreMemory::line)
                .collect(Collectors.joining("\n"));
    }

    static String line(MemoryRecordSummary memory) {
        return "- [%s] %s".formatted(memory.createdAt(), memory.content().text());
    }

    String remember(String statement) {
        var message = Conversational.builder()
                .role(Role.USER)
                .content(Content.fromText(statement))
                .build();
        var response = this.client.createEvent(request -> request
                .memoryId(this.memoryId)
                .actorId(this.actorId)
                .sessionId(this.sessionId)
                .eventTimestamp(Instant.now())
                .payload(PayloadType.fromConversational(message)));
        return "Remembered as event " + response.event().eventId();
    }
}
