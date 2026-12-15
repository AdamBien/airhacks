package airhacks.yoda.transformation.control;

import module java.base;
import com.anthropic.core.JsonValue;
import com.anthropic.models.beta.agents.AgentCreateParams;
import com.anthropic.models.beta.agents.BetaManagedAgentsCustomToolInputSchema;
import com.anthropic.models.beta.agents.BetaManagedAgentsCustomToolParams;
import com.anthropic.models.beta.agents.BetaManagedAgentsModel;
import com.anthropic.models.beta.environments.BetaCloudConfigParams;
import com.anthropic.models.beta.environments.BetaLimitedNetworkParams;
import com.anthropic.models.beta.environments.EnvironmentCreateParams;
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

    static AgentCreateParams agent() {
        return AgentCreateParams.builder()
                .name(NAME)
                .model(BetaManagedAgentsModel.of(MODEL))
                .system(SYSTEM)
                .addTool(tool(FileTools.READ_TEXT_FILE,
                        "Reads a UTF-8 text file from the working directory and returns its content.",
                        Map.of(PATH, "Path of the file to read, relative to the working directory")))
                .addTool(tool(FileTools.WRITE_TEXT_FILE,
                        "Writes UTF-8 text to a file in the working directory, replacing an existing file.",
                        Map.of(PATH, "Path of the file to write, relative to the working directory",
                                CONTENT, "The complete text to write")))
                .build();
    }

    /// The tools run in this JVM: the cloud container of the session stays unused
    /// and gets no network access.
    static EnvironmentCreateParams environment() {
        return EnvironmentCreateParams.builder()
                .name(NAME)
                .config(BetaCloudConfigParams.builder()
                        .networking(BetaLimitedNetworkParams.builder()
                                .allowPackageManagers(false)
                                .allowMcpServers(false)
                                .build())
                        .build())
                .build();
    }

    static BetaManagedAgentsCustomToolParams tool(String name, String description, Map<String, String> parameters) {
        return BetaManagedAgentsCustomToolParams.builder()
                .name(name)
                .description(description)
                .inputSchema(BetaManagedAgentsCustomToolInputSchema.builder()
                        .properties(properties(parameters))
                        .required(parameters.keySet().stream().sorted().toList())
                        .build())
                .build();
    }

    static BetaManagedAgentsCustomToolInputSchema.Properties properties(Map<String, String> parameters) {
        return BetaManagedAgentsCustomToolInputSchema.Properties.builder()
                .additionalProperties(parameters.entrySet().stream()
                        .collect(Collectors.toMap(Map.Entry::getKey, AgentDefinition::stringParameter)))
                .build();
    }

    static JsonValue stringParameter(Map.Entry<String, String> parameter) {
        return JsonValue.from(Map.of("type", "string", "description", parameter.getValue()));
    }
}
