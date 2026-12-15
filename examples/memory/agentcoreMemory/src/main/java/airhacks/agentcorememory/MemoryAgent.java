package airhacks.agentcorememory;

import airhacks.zsmith.agent.boundary.Agent;
import airhacks.zsmith.logging.control.Log;

/// A zsmith agent for AgentCore Runtime whose long-term memory is AgentCore Memory.
/// zsmith comes from Maven Central and stays zero-dependency; the AWS SDK is a dependency
/// of this example only.
public interface MemoryAgent {

    String NAME = "memory-agent";

    /// The port the AgentCore Runtime contract expects.
    int PORT = 8080;

    static void main(String... args) {
        var memory = AgentCoreMemory.fromEnvironment(NAME);
        new Agent(NAME, """
                You are a helpful assistant with a long-term memory.
                Use search_agentcore_memory before you answer a question that earlier sessions could bear on.
                Use remember_in_agentcore for durable facts and preferences of the user, one statement per call.
                You are served over HTTP: communicate only through your response text.
                Be concise and accurate.
                """)
                .withTools(memory.tools())
                .withAgentCoreServer(PORT);
        Log.agent("%s ready on port %d, memory %s".formatted(NAME, PORT, memory.memoryId()));
    }
}
