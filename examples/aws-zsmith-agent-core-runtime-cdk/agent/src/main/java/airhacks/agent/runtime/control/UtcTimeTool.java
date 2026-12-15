package airhacks.agent.runtime.control;

import airhacks.zsmith.tools.control.RecordTool;
import airhacks.zsmith.tools.entity.Describe;
import java.time.Instant;

@Describe("Returns the current instant in UTC, ISO-8601 formatted, e.g. 2026-12-14T18:32:05.123Z. Call it whenever the current time or date is needed.")
public record UtcTimeTool() implements RecordTool {

    @Override
    public String execute() {
        return Instant.now().toString();
    }
}
