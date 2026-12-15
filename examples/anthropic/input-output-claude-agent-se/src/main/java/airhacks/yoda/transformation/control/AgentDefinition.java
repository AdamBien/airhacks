package airhacks.yoda.transformation.control;

import module java.base;
import org.json.JSONObject;
import airhacks.yoda.files.control.FileTools;

public interface AgentDefinition {

    String NAME = "yoda-transformer";
    String MODEL = "claude-opus-5-5";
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

    static JSONObject agent() {
        return new JSONObject()
                .put("name", NAME)
                .put("model", MODEL)
                .put("system", SYSTEM)
                .put("tools", List.of(
                        tool(FileTools.READ_TEXT_FILE,
                                "Reads a UTF-8 text file from the working directory and returns its content.",
                                Map.of(PATH, "Path of the file to read, relative to the working directory")),
                        tool(FileTools.WRITE_TEXT_FILE,
                                "Writes UTF-8 text to a file in the working directory, replacing an existing file.",
                                Map.of(PATH, "Path of the file to write, relative to the working directory",
                                        CONTENT, "The complete text to write"))));
    }

    /// The tools run in this JVM: the cloud container of the session stays unused
    /// and gets no network access.
    static JSONObject environment() {
        return new JSONObject()
                .put("name", NAME)
                .put("config", Map.of(
                        "type", "cloud",
                        "networking", Map.of(
                                "type", "limited",
                                "allow_package_managers", false,
                                "allow_mcp_servers", false)));
    }

    static JSONObject tool(String name, String description, Map<String, String> parameters) {
        return new JSONObject()
                .put("type", "custom")
                .put("name", name)
                .put("description", description)
                .put("input_schema", Map.of(
                        "type", "object",
                        "properties", properties(parameters),
                        "required", parameters.keySet().stream().sorted().toList()));
    }

    static Map<String, Map<String, String>> properties(Map<String, String> parameters) {
        return parameters.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, AgentDefinition::stringParameter));
    }

    static Map<String, String> stringParameter(Map.Entry<String, String> parameter) {
        return Map.of("type", "string", "description", parameter.getValue());
    }
}
