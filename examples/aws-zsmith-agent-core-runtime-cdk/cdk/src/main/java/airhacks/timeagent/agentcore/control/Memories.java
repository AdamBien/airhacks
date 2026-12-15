package airhacks.timeagent.agentcore.control;

import software.amazon.awscdk.Duration;
import software.amazon.awscdk.services.bedrockagentcore.IMemory;
import software.amazon.awscdk.services.bedrockagentcore.Memory;
import software.amazon.awscdk.services.bedrockagentcore.MemoryProps;
import software.constructs.Construct;

public interface Memories {

    /// The environment variable that tells the agent where to find the memory.
    String ARN_VARIABLE = "AGENTCORE_MEMORY_ARN";
    int EVENT_RETENTION_DAYS = 30;

    /// Without a memory strategy the memory holds short-term events only: the facts the agent is asked to remember.
    static IMemory facts(Construct scope, String appName) {
        return new Memory(scope, "TimeAgentMemory", MemoryProps.builder()
                .memoryName(appName)
                .description("facts the %s is asked to remember".formatted(appName))
                .expirationDuration(Duration.days(EVENT_RETENTION_DAYS))
                .build());
    }
}
