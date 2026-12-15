package airhacks.qmp.tools.control;

import dev.langchain4j.agent.tool.Tool;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CharacterCounter {

    @Tool(name = "count-characters", value = "counts the characters of a text")
    public int countCharacters(String text) {
        return text.codePointCount(0, text.length());
    }
}
