package airhacks.qmp.agent.control;

import static java.lang.System.Logger.Level.INFO;
import dev.langchain4j.observability.api.event.ToolExecutedEvent;
import dev.langchain4j.service.Result;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;

/// Writes what the agent does for a question to the log, so that a developer can follow it.
@ApplicationScoped
public class StepLog {

    static final System.Logger LOGGER = System.getLogger(StepLog.class.getName());

    void onStep(@Observes ToolExecutedEvent step) {
        var request = step.request();
        LOGGER.log(INFO, "step: tool={0} inputs={1} outcome={2}", request.name(), request.arguments(), step.resultText());
    }

    public void answered(Result<String> result) {
        if (result.toolExecutions().isEmpty()) {
            LOGGER.log(INFO, "the agent used no tool");
        }
        LOGGER.log(INFO, "answer after {0} steps: {1}", result.toolExecutions().size(), result.content());
    }
}
