package airhacks.qmp.agent.control;

import airhacks.qmp.tools.control.Calculator;
import airhacks.qmp.tools.control.CharacterCounter;
import airhacks.qmp.tools.control.CurrentTime;
import airhacks.qmp.tools.control.RandomNumbers;
import dev.langchain4j.service.Result;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;

@RegisterAiService(
        tools = { Calculator.class, CharacterCounter.class, CurrentTime.class, RandomNumbers.class },
        maxToolCallingRoundTrips = Agent.MAX_STEPS)
public interface Agent {

    int MAX_STEPS = 10;

    @SystemMessage("""
            You answer one question at a time.
            Use a tool whenever one of your tools can compute or look up what the question needs,
            instead of working it out yourself.
            When a tool rejects your inputs, correct them and try again, or explain the problem in your answer.
            Answer in plain text, briefly.
            """)
    Result<String> answer(@UserMessage String question);
}
