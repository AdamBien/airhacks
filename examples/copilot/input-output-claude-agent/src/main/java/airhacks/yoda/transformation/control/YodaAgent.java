package airhacks.yoda.transformation.control;

import module java.base;
import com.microsoft.copilot.CopilotClient;
import com.microsoft.copilot.generated.AssistantMessageEvent;
import com.microsoft.copilot.rpc.CopilotClientMode;
import com.microsoft.copilot.rpc.CopilotClientOptions;
import com.microsoft.copilot.rpc.MessageOptions;
import airhacks.yoda.transformation.entity.Files2Transform;

public interface YodaAgent {

    Duration TIMEOUT = Duration.ofMinutes(5);

    static void transform(Path workingDirectory, Files2Transform files) {
        // the coding agent mode shares the login of the Copilot CLI, the session narrows it down to the file tools
        var options = new CopilotClientOptions().setMode(CopilotClientMode.CODING_AGENT);
        try (var client = new CopilotClient(options)) {
            client.start().join();
            try (var session = client.createSession(AgentDefinition.session(workingDirectory)).join()) {
                IO.println("session: " + session.getSessionId());
                session.on(AssistantMessageEvent.class, message -> text(message).ifPresent(IO::println));
                // the tool calls are answered by the handlers of the tools while this waits for the idle session
                session.sendAndWait(new MessageOptions().setPrompt(files.asInstruction()), TIMEOUT.toMillis())
                        .join();
            }
        }
    }

    /// A message which only requests tool calls carries no text.
    static Optional<String> text(AssistantMessageEvent message) {
        return Optional.ofNullable(message.getData())
                .map(data -> data.content())
                .filter(Predicate.not(String::isBlank));
    }
}
