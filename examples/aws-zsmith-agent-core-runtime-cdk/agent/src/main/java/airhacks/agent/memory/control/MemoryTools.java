package airhacks.agent.memory.control;

import airhacks.zsmith.tools.boundary.Tool;
import java.util.List;
import java.util.Optional;

/// The `remember` and `recall` tools of the memory the deployment names.
public interface MemoryTools {

    /// Set by the deployment to the ARN of the AgentCore Memory.
    String MEMORY_ARN_VARIABLE = "AGENTCORE_MEMORY_ARN";

    static List<Tool> configured() {
        return forMemory(System.getenv(MEMORY_ARN_VARIABLE));
    }

    /// No tools without a memory: outside a deployment the agent serves without remembering.
    static List<Tool> forMemory(String memoryArn) {
        return Optional.ofNullable(memoryArn)
                .filter(arn -> !arn.isBlank())
                .map(AgentCoreMemory::of)
                .map(MemoryTools::backedBy)
                .orElse(List.of());
    }

    static List<Tool> backedBy(AgentCoreMemory memory) {
        return List.of(
                RememberTool.create(memory::remember),
                RecallTool.create(memory::facts));
    }
}
