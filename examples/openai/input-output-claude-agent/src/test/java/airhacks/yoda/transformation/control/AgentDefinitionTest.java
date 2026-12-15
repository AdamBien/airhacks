package airhacks.yoda.transformation.control;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.List;
import org.junit.jupiter.api.Test;
import com.openai.core.JsonValue;
import airhacks.yoda.files.control.FileTools;

class AgentDefinitionTest {

    @Test
    void requestDeclaresTheFileToolsWithTheirRequiredParameters() {
        var tools = AgentDefinition.request().input("transform").build().tools().orElseThrow().stream()
                .map(tool -> tool.asFunction())
                .toList();

        assertThat(tools).extracting(tool -> tool.nameOrThrow())
                .containsExactly(FileTools.READ_TEXT_FILE, FileTools.WRITE_TEXT_FILE);
        assertThat(tools).extracting(tool -> tool.parametersOrThrow()._allProperties().get("required"))
                .containsExactly(JsonValue.from(List.of("path")), JsonValue.from(List.of("content", "path")));
    }

    @Test
    void requestCarriesTheSystemPrompt() {
        var request = AgentDefinition.request().input("transform").build();

        assertThat(request.instructions()).contains(AgentDefinition.SYSTEM);
    }
}
