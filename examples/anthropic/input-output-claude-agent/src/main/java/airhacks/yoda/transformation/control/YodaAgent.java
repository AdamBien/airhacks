package airhacks.yoda.transformation.control;

import module java.base;
import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.models.beta.sessions.SessionCreateParams;
import com.anthropic.models.beta.sessions.events.BetaManagedAgentsAgentCustomToolUseEvent;
import com.anthropic.models.beta.sessions.events.BetaManagedAgentsAgentMessageEvent;
import com.anthropic.models.beta.sessions.events.BetaManagedAgentsStreamSessionEvents;
import com.anthropic.models.beta.sessions.events.BetaManagedAgentsUserCustomToolResultEventParams;
import com.anthropic.models.beta.sessions.events.BetaManagedAgentsUserMessageEventParams;
import com.anthropic.models.beta.sessions.events.EventSendParams;
import airhacks.yoda.files.control.FileTools;
import airhacks.yoda.transformation.entity.AgentReference;
import airhacks.yoda.transformation.entity.Files2Transform;

public interface YodaAgent {

    String REFERENCE_STORE = ".yoda-agent.properties";

    static void transform(Path workingDirectory, Files2Transform files) {
        var client = AnthropicOkHttpClient.fromEnv();
        var reference = reference(client, workingDirectory.resolve(REFERENCE_STORE));
        var session = client.beta()
                .sessions()
                .create(SessionCreateParams.builder()
                .agent(reference.agentId())
                .environmentId(reference.environmentId())
                .title("yoda: %s -> %s".formatted(files.input(), files.output()))
                .build());
        IO.println("session: " + session.id());
        converse(client, session.id(), workingDirectory, files);
    }

    static AgentReference reference(AnthropicClient client, Path store) {
        if (Files.exists(store)) {
            return AgentReference.load(store);
        }
        return new AgentReference(
                client.beta().agents().create(AgentDefinition.agent()).id(),
                client.beta().environments().create(AgentDefinition.environment()).id())
                .save(store);
    }

    static void converse(AnthropicClient client, String sessionId, Path workingDirectory, Files2Transform files) {
        var events = client.beta().sessions().events();
        // the stream delivers only what happens after it opens: it has to be open before the message is sent
        try (var stream = events.streamStreaming(sessionId)) {
            events.send(sessionId, EventSendParams.builder()
                    .addEvent(BetaManagedAgentsUserMessageEventParams.builder()
                            .addTextContent(files.asInstruction())
                            .build())
                    .build());
            // a loop, not a stream pipeline: answering a tool call is a side effect which has to
            // happen before the next event is pulled
            for (var event : stream) {
                if (event.isSessionError()) {
                    throw new IllegalStateException("session failed: " + event.asSessionError());
                }
                if (isFinished(event)) {
                    return;
                }
                event.agentMessage().map(YodaAgent::text).ifPresent(IO::println);
                event.agentCustomToolUse()
                        .map(call -> execute(workingDirectory, call))
                        .map(result -> EventSendParams.builder().addEvent(result).build())
                        .ifPresent(result -> events.send(sessionId, result));
            }
        }
    }

    /// An idle session with `requires_action` waits for a tool result and is not finished.
    static boolean isFinished(BetaManagedAgentsStreamSessionEvents event) {
        return event.isSessionStatusTerminated()
                || event.sessionStatusIdle().filter(idle -> !idle.stopReason().isRequiresAction()).isPresent();
    }

    static String text(BetaManagedAgentsAgentMessageEvent message) {
        return message.content().stream()
                .flatMap(block -> block.text().stream())
                .map(block -> block.text())
                .collect(Collectors.joining());
    }

    static BetaManagedAgentsUserCustomToolResultEventParams execute(Path workingDirectory,
            BetaManagedAgentsAgentCustomToolUseEvent call) {
        IO.println("tool: " + call.name());
        var result = BetaManagedAgentsUserCustomToolResultEventParams.builder().customToolUseId(call.id());
        try {
            return result.addTextContent(invoke(workingDirectory, call)).build();
        } catch (RuntimeException e) {
            // reported instead of rethrown: the agent sees the failure and can correct its call
            return result.addTextContent(String.valueOf(e.getMessage())).isError(true).build();
        }
    }

    static String invoke(Path workingDirectory, BetaManagedAgentsAgentCustomToolUseEvent call) {
        var arguments = call.input()._additionalProperties();
        var path = arguments.get(AgentDefinition.PATH).asStringOrThrow();
        return switch (call.name()) {
            case FileTools.READ_TEXT_FILE -> FileTools.readTextFile(workingDirectory, path);
            case FileTools.WRITE_TEXT_FILE -> FileTools.writeTextFile(workingDirectory, path,
                    arguments.get(AgentDefinition.CONTENT).asStringOrThrow());
            default -> throw new IllegalArgumentException("unknown tool: " + call.name());
        };
    }
}
