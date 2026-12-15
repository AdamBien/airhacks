package airhacks.yoda.transformation.control;

import module java.base;
import org.json.JSONObject;
import airhacks.yoda.files.control.FileTools;
import airhacks.yoda.transformation.entity.AgentReference;
import airhacks.yoda.transformation.entity.Files2Transform;

public interface YodaAgent {

    String REFERENCE_STORE = ".yoda-agent.properties";
    String TYPE = "type";
    String ID = "id";
    String NAME = "name";

    static void transform(Path workingDirectory, Files2Transform files) {
        var reference = reference(workingDirectory.resolve(REFERENCE_STORE));
        var sessionId = ManagedAgents.post("sessions", new JSONObject()
                .put("agent", reference.agentId())
                .put("environment_id", reference.environmentId())
                .put("title", "yoda: %s -> %s".formatted(files.input(), files.output())))
                .getString(ID);
        IO.println("session: " + sessionId);
        converse(sessionId, workingDirectory, files);
    }

    static AgentReference reference(Path store) {
        if (Files.exists(store)) {
            return AgentReference.load(store);
        }
        return new AgentReference(
                ManagedAgents.post("agents", AgentDefinition.agent()).getString(ID),
                ManagedAgents.post("environments", AgentDefinition.environment()).getString(ID))
                .save(store);
    }

    static void converse(String sessionId, Path workingDirectory, Files2Transform files) {
        // the stream delivers only what happens after it opens: it has to be open before the message is sent
        try (var events = ManagedAgents.events(sessionId)) {
            send(sessionId, userMessage(files.asInstruction()));
            // sequential and lazy: a tool call is answered before the next event is pulled
            events.takeWhile(Predicate.not(YodaAgent::isFinished))
                    .forEach(event -> react(sessionId, workingDirectory, event));
        }
    }

    static void react(String sessionId, Path workingDirectory, JSONObject event) {
        switch (event.getString(TYPE)) {
            case "session.error" -> throw new IllegalStateException("session failed: " + event);
            case "agent.message" -> IO.println(text(event));
            case "agent.custom_tool_use" -> send(sessionId, execute(workingDirectory, event));
            default -> {
            }
        }
    }

    /// An idle session with `requires_action` waits for a tool result and is not finished.
    static boolean isFinished(JSONObject event) {
        return switch (event.getString(TYPE)) {
            case "session.status_terminated" -> true;
            case "session.status_idle" -> !"requires_action".equals(event.getJSONObject("stop_reason").getString(TYPE));
            default -> false;
        };
    }

    static String text(JSONObject message) {
        return StreamSupport.stream(message.getJSONArray("content").spliterator(), false)
                .map(JSONObject.class::cast)
                .map(block -> block.optString("text"))
                .collect(Collectors.joining());
    }

    static JSONObject execute(Path workingDirectory, JSONObject call) {
        IO.println("tool: " + call.getString(NAME));
        try {
            return toolResult(call, invoke(workingDirectory, call), false);
        } catch (RuntimeException e) {
            // reported instead of rethrown: the agent sees the failure and can correct its call
            return toolResult(call, String.valueOf(e.getMessage()), true);
        }
    }

    static String invoke(Path workingDirectory, JSONObject call) {
        var arguments = call.getJSONObject("input");
        var path = arguments.getString(AgentDefinition.PATH);
        return switch (call.getString(NAME)) {
            case FileTools.READ_TEXT_FILE -> FileTools.readTextFile(workingDirectory, path);
            case FileTools.WRITE_TEXT_FILE -> FileTools.writeTextFile(workingDirectory, path,
                    arguments.getString(AgentDefinition.CONTENT));
            default -> throw new IllegalArgumentException("unknown tool: " + call.getString(NAME));
        };
    }

    static void send(String sessionId, JSONObject event) {
        ManagedAgents.post("sessions/%s/events".formatted(sessionId), new JSONObject().put("events", List.of(event)));
    }

    static JSONObject userMessage(String text) {
        return new JSONObject()
                .put(TYPE, "user.message")
                .put("content", textContent(text));
    }

    static JSONObject toolResult(JSONObject call, String text, boolean isError) {
        return new JSONObject()
                .put(TYPE, "user.custom_tool_result")
                .put("custom_tool_use_id", call.getString(ID))
                .put("content", textContent(text))
                .put("is_error", isError);
    }

    static List<Map<String, String>> textContent(String text) {
        return List.of(Map.of(TYPE, "text", "text", text));
    }
}
