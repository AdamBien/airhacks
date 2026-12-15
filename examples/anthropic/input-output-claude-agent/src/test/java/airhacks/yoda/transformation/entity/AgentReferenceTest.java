package airhacks.yoda.transformation.entity;

import static org.assertj.core.api.Assertions.assertThat;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AgentReferenceTest {

    @TempDir
    Path directory;

    @Test
    void savedReferenceIsLoaded() {
        var store = this.directory.resolve("agent.properties");
        var reference = new AgentReference("agent_1", "env_1").save(store);

        assertThat(AgentReference.load(store)).isEqualTo(reference);
    }
}
