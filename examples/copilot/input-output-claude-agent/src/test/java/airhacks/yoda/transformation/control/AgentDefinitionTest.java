package airhacks.yoda.transformation.control;

import static org.assertj.core.api.Assertions.assertThat;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.copilot.SystemMessageMode;
import com.microsoft.copilot.rpc.ToolDefinition;
import com.microsoft.copilot.rpc.ToolInvocation;
import com.microsoft.copilot.rpc.ToolResultObject;
import airhacks.yoda.files.control.FileTools;

class AgentDefinitionTest {

    @TempDir
    Path workingDirectory;

    @Test
    void sessionDeclaresTheFileToolsWithTheirRequiredParameters() {
        var tools = AgentDefinition.session(this.workingDirectory).getTools().getDefinitions();

        assertThat(tools).extracting(ToolDefinition::name)
                .containsExactly(FileTools.READ_TEXT_FILE, FileTools.WRITE_TEXT_FILE);
        assertThat(tools).extracting(tool -> (Object) ((Map<?, ?>) tool.parameters()).get("required"))
                .containsExactly(List.of("path"), List.of("content", "path"));
    }

    @Test
    void sessionReplacesTheSystemPromptAndExposesOnlyTheFileTools() {
        var session = AgentDefinition.session(this.workingDirectory);

        assertThat(session.getSystemMessage().getMode()).isEqualTo(SystemMessageMode.REPLACE);
        assertThat(session.getTools().getAvailableTools())
                .containsExactly("custom:read_text_file", "custom:write_text_file");
        assertThat(session.getPermissions().getOnRequest()).isNull();
    }

    @Test
    void toolsWriteAndReadInTheWorkingDirectory() {
        var written = invoke(FileTools.WRITE_TEXT_FILE, Map.of("path", "yoda.txt", "content", "Simple, code is."));
        var read = invoke(FileTools.READ_TEXT_FILE, Map.of("path", "yoda.txt"));

        assertThat(written.resultType()).isEqualTo("success");
        assertThat(read.textResultForLlm()).isEqualTo("Simple, code is.");
    }

    @Test
    void failingToolCallIsReportedToTheAgent() {
        var outside = invoke(FileTools.READ_TEXT_FILE, Map.of("path", "../secret.txt"));
        var incomplete = invoke(FileTools.WRITE_TEXT_FILE, Map.of("path", "yoda.txt"));

        assertThat(outside.resultType()).isEqualTo("error");
        assertThat(outside.textResultForLlm()).contains("../secret.txt");
        assertThat(incomplete.resultType()).isEqualTo("error");
        assertThat(incomplete.textResultForLlm()).contains("content");
    }

    ToolResultObject invoke(String name, Map<String, String> arguments) {
        var tool = AgentDefinition.tools(this.workingDirectory).stream()
                .filter(candidate -> candidate.name().equals(name))
                .findFirst()
                .orElseThrow();
        var invocation = new ToolInvocation()
                .setToolName(name)
                .setArguments(new ObjectMapper().valueToTree(arguments));
        return (ToolResultObject) tool.handler().invoke(invocation).join();
    }
}
