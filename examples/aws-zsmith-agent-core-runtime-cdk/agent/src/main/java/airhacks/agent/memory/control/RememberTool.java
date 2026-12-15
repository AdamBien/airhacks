package airhacks.agent.memory.control;

import airhacks.zsmith.tools.boundary.Tool;
import java.util.function.Consumer;

public interface RememberTool {

    String NAME = "remember";

    enum Field { fact }

    static Tool create(Consumer<String> memory) {
        return Tool.of(
                NAME,
                "Stores one fact permanently, so that it is still known in later conversations. Call it whenever the user asks to remember, note, or keep something.",
                Tool.schema(Tool.Prop.string(Field.fact,
                        "The fact as one self-contained sentence, e.g. 'The favorite color of the user is green.'")),
                input -> {
                    var fact = input.getString(Field.fact.name());
                    memory.accept(fact);
                    return "Remembered: " + fact;
                });
    }
}
