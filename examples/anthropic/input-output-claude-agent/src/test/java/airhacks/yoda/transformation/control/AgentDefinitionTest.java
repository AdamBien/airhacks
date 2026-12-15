package airhacks.yoda.transformation.control;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.List;
import org.junit.jupiter.api.Test;
import airhacks.yoda.files.control.FileTools;

class AgentDefinitionTest {

    @Test
    void agentDeclaresTheFileToolsWithTheirRequiredParameters() {
        var tools = AgentDefinition.agent().tools().orElseThrow().stream()
                .map(tool -> tool.asCustom())
                .toList();

        assertThat(tools).extracting(tool -> tool.name())
                .containsExactly(FileTools.READ_TEXT_FILE, FileTools.WRITE_TEXT_FILE);
        assertThat(tools).extracting(tool -> tool.inputSchema().required().orElseThrow())
                .containsExactly(List.of("path"), List.of("content", "path"));
    }

    @Test
    void environmentHasNoNetworkAccess() {
        var networking = AgentDefinition.environment().config().orElseThrow()
                .cloud().orElseThrow()
                .networking().orElseThrow()
                .limited().orElseThrow();

        assertThat(networking.allowPackageManagers()).contains(false);
        assertThat(networking.allowMcpServers()).contains(false);
        assertThat(networking.allowedHosts().orElse(List.of())).isEmpty();
    }
}
