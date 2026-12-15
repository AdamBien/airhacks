package airhacks.agent.runtime.boundary;

import static airhacks.agent.runtime.Requirement.Rn.R1_1;
import static airhacks.agent.runtime.Requirement.Rn.R1_2;
import static airhacks.agent.runtime.Requirement.Rn.R1_3;
import static airhacks.agent.runtime.Requirement.Rn.R1_4;
import static airhacks.agent.runtime.Requirement.Rn.R2_1;
import static airhacks.agent.runtime.Requirement.Rn.R3_1;
import static airhacks.agent.runtime.Requirement.Rn.R3_2;
import static airhacks.agent.runtime.Requirement.Rn.R3_3;
import static airhacks.agent.runtime.Requirement.Rn.R3_4;
import airhacks.agent.memory.control.MemoryTools;
import airhacks.agent.runtime.Requirement;
import airhacks.agent.runtime.control.UtcTimeTool;
import airhacks.zsmith.agent.boundary.Agent;
import airhacks.zsmith.tools.boundary.Tool;
import java.util.List;

public interface AgentRuntime {

    int AGENT_CORE_PORT = 8080;
    String AGENT_NAME = "timeagent";
    String SYSTEM_PROMPT = """
            You are a time agent that answers every request with the current UTC time.

            Use the utc_time tool to read the current instant. Call it on every request, never answer from memory.

            Always include the instant exactly as the tool returned it.
            Treat every request as a request for the current time, even if it is empty, malformed, or about something else.
            Be concise: answer in one sentence.
            """;

    /// Appended only when the deployment names a memory: a prompt must not announce tools the agent lacks.
    String MEMORY_PROMPT = """

            You also keep facts for the user.
            When the request asks to remember, note, or keep something, store it with the remember tool and confirm what you stored.
            When the request asks about something told or remembered earlier, read the facts with the recall tool and answer from them; say so if the fact is not among them.
            Never answer such a question from the conversation alone, and still include the current instant.
            """;

    @Requirement({R1_1, R1_2, R1_3, R1_4, R3_1, R3_2, R3_3, R3_4})
    static Agent timeAgent() {
        return timeAgent(MemoryTools.configured());
    }

    static Agent timeAgent(List<Tool> memoryTools) {
        var systemPrompt = memoryTools.isEmpty() ? SYSTEM_PROMPT : SYSTEM_PROMPT + MEMORY_PROMPT;
        return new Agent(AGENT_NAME, systemPrompt)
                .withTool(Tool.of(UtcTimeTool.class))
                .withTools(memoryTools);
    }

    @Requirement({R2_1})
    static void serve(int port) {
        timeAgent().withAgentCoreServer(port);
    }

    static void serve() {
        serve(AGENT_CORE_PORT);
    }

}
