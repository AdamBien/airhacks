package airhacks.yoda.transformation.control;

import module java.base;
import com.microsoft.copilot.SystemMessageMode;
import com.microsoft.copilot.rpc.CreateSessionOptions;
import com.microsoft.copilot.rpc.SessionToolOptions;
import com.microsoft.copilot.rpc.SystemMessageConfig;
import com.microsoft.copilot.rpc.ToolDefinition;
import com.microsoft.copilot.rpc.ToolInvocation;
import com.microsoft.copilot.rpc.ToolResultObject;
import com.microsoft.copilot.rpc.ToolSet;
import airhacks.yoda.files.control.FileTools;

public interface AgentDefinition {

    String MODEL = "claude-opus-5.5";
    String PATH = "path";
    String CONTENT = "content";

    String SYSTEM = """
            You rewrite text so that it sounds like Yoda from Star Wars.
            Use the read_text_file tool to load the source text and the write_text_file tool to store your result.
            Keep the meaning, the facts and the paragraph structure of the source. Change only the voice:
            inverted word order (object-subject-verb), short sentences, the occasional "hmm" or "yes".
            Write only the transformed text to the file, without title or commentary.
            After the file is written, answer with one short sentence.
            """;

    /// The system prompt replaces the one of the coding agent, and only the two file tools
    /// are available: the shell, file and web tools built into the runtime stay out of reach.
    /// No permission handler is registered, so everything asking for a permission is denied.
    static CreateSessionOptions session(Path workingDirectory) {
        return new CreateSessionOptions()
                .setModel(MODEL)
                .setSystemMessage(new SystemMessageConfig()
                        .setMode(SystemMessageMode.REPLACE)
                        .setContent(SYSTEM))
                .setTools(new SessionToolOptions()
                        .setDefinitions(tools(workingDirectory))
                        .setAvailableTools(new ToolSet()
                                .addCustom(FileTools.READ_TEXT_FILE)
                                .addCustom(FileTools.WRITE_TEXT_FILE)));
    }

    static List<ToolDefinition> tools(Path workingDirectory) {
        return List.of(
                tool(FileTools.READ_TEXT_FILE,
                        "Reads a UTF-8 text file from the working directory and returns its content.",
                        Map.of(PATH, "Path of the file to read, relative to the working directory"),
                        arguments -> FileTools.readTextFile(workingDirectory, arguments.get(PATH))),
                tool(FileTools.WRITE_TEXT_FILE,
                        "Writes UTF-8 text to a file in the working directory, replacing an existing file.",
                        Map.of(PATH, "Path of the file to write, relative to the working directory",
                                CONTENT, "The complete text to write"),
                        arguments -> FileTools.writeTextFile(workingDirectory, arguments.get(PATH),
                                arguments.get(CONTENT))));
    }

    /// The tools are confined to the working directory and therefore run without a permission request.
    static ToolDefinition tool(String name, String description, Map<String, String> parameters,
            Function<Map<String, String>, String> implementation) {
        return ToolDefinition.createSkipPermission(name, description, schema(parameters),
                invocation -> CompletableFuture.completedFuture(execute(parameters.keySet(), implementation, invocation)));
    }

    static Map<String, Object> schema(Map<String, String> parameters) {
        return Map.of(
                "type", "object",
                "properties", parameters.entrySet().stream()
                        .collect(Collectors.toMap(Map.Entry::getKey, AgentDefinition::stringParameter)),
                "required", parameters.keySet().stream().sorted().toList());
    }

    static Map<String, String> stringParameter(Map.Entry<String, String> parameter) {
        return Map.of("type", "string", "description", parameter.getValue());
    }

    static ToolResultObject execute(Set<String> parameters, Function<Map<String, String>, String> implementation,
            ToolInvocation invocation) {
        IO.println("tool: " + invocation.getToolName());
        try {
            return ToolResultObject.success(implementation.apply(arguments(parameters, invocation)));
        } catch (RuntimeException e) {
            // reported instead of rethrown: the agent sees the failure and can correct its call
            var message = String.valueOf(e.getMessage());
            return ToolResultObject.error(message, message);
        }
    }

    static Map<String, String> arguments(Set<String> parameters, ToolInvocation invocation) {
        var arguments = Optional.ofNullable(invocation.getArguments()).orElse(Map.of());
        return parameters.stream().collect(Collectors.toMap(Function.identity(), parameter -> {
            if (arguments.get(parameter) instanceof String value) {
                return value;
            }
            throw new IllegalArgumentException("missing string parameter: " + parameter);
        }));
    }
}
