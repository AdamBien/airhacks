package airhacks.agent.memory.control;

import airhacks.zsmith.tools.boundary.Tool;
import java.util.List;
import java.util.function.Supplier;

public interface RecallTool {

    String NAME = "recall";
    String NOTHING_REMEMBERED = "Nothing is remembered yet.";

    static Tool create(Supplier<List<String>> memory) {
        return Tool.of(
                NAME,
                "Returns every fact stored with the remember tool, oldest first, one per line. Call it whenever the user asks about something that was told or remembered earlier; when facts contradict each other, the later one wins.",
                input -> {
                    var facts = memory.get();
                    return facts.isEmpty() ? NOTHING_REMEMBERED : String.join("\n", facts);
                });
    }
}
