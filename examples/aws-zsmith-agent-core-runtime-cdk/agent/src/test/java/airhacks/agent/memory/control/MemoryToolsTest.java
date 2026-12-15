package airhacks.agent.memory.control;

import static org.assertj.core.api.Assertions.assertThat;

import airhacks.zsmith.json.JSONObject;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class MemoryToolsTest {

    @Test
    @DisplayName("R3.1 — the remember tool stores the fact in the memory")
    void rememberStoresFact() {
        var memory = new ArrayList<String>();
        var remember = RememberTool.create(memory::add);
        var result = remember.execute(new JSONObject().put("fact", "duke is a mascot"));
        assertThat(remember.toolName()).isEqualTo("remember");
        assertThat(memory).containsExactly("duke is a mascot");
        assertThat(result).contains("duke is a mascot");
    }

    @Test
    @DisplayName("R3.2 — the recall tool returns the facts from the memory, oldest first")
    void recallReturnsFacts() {
        var recall = RecallTool.create(() -> List.of("duke is a mascot", "java is 30"));
        assertThat(recall.toolName()).isEqualTo("recall");
        assertThat(recall.execute(new JSONObject())).isEqualTo("duke is a mascot\njava is 30");
    }

    @Test
    @DisplayName("R3.2 — the recall tool states that nothing is remembered yet")
    void recallWithoutFacts() {
        var recall = RecallTool.create(List::of);
        assertThat(recall.execute(new JSONObject())).isEqualTo(RecallTool.NOTHING_REMEMBERED);
    }

    @ParameterizedTest(name = "R3.4 — no memory named ({0}) yields no memory tools")
    @NullSource
    @ValueSource(strings = {"", " "})
    void noMemoryNoTools(String memoryArn) {
        assertThat(MemoryTools.forMemory(memoryArn)).isEmpty();
    }

    @Test
    @DisplayName("R3.1 R3.2 — a named memory yields the remember and the recall tool")
    void namedMemoryYieldsBothTools() {
        var tools = MemoryTools.forMemory("arn:aws:bedrock-agentcore:eu-central-1:123456789012:memory/timeagent-AbCdEf1234");
        assertThat(tools).extracting(tool -> tool.toolName()).containsExactly("remember", "recall");
    }
}
