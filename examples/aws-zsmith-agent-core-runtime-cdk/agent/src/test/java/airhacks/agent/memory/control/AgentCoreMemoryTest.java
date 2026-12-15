package airhacks.agent.memory.control;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import software.amazon.awssdk.regions.Region;

class AgentCoreMemoryTest {

    static final String MEMORY_ARN = "arn:aws:bedrock-agentcore:eu-central-1:123456789012:memory/timeagent-AbCdEf1234";

    @Test
    void regionOfMemoryArn() {
        assertThat(AgentCoreMemory.region(MEMORY_ARN)).isEqualTo(Region.EU_CENTRAL_1);
    }

    @Test
    void memoryIdOfMemoryArn() {
        assertThat(AgentCoreMemory.memoryId(MEMORY_ARN)).isEqualTo("timeagent-AbCdEf1234");
    }
}
