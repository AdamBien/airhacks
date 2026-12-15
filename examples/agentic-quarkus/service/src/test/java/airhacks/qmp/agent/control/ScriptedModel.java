package airhacks.qmp.agent.control;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.exception.InternalServerException;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;

/// Stands in for the language model in tests: replies with a prepared script instead of calling out.
@Alternative
@Priority(1)
@ApplicationScoped
public class ScriptedModel implements ChatModel {

    Deque<AiMessage> script = new ArrayDeque<>();
    AiMessage endless;
    boolean unavailable;
    List<ChatRequest> requests = new ArrayList<>();

    public static AiMessage toolRequest(String tool, String inputs) {
        return AiMessage.from(ToolExecutionRequest.builder()
                .id("call-" + System.nanoTime())
                .name(tool)
                .arguments(inputs)
                .build());
    }

    public void replies(AiMessage... messages) {
        reset();
        this.script.addAll(List.of(messages));
    }

    public void repliesEndlessly(AiMessage message) {
        reset();
        this.endless = message;
    }

    public void isUnavailable() {
        reset();
        this.unavailable = true;
    }

    void reset() {
        this.script.clear();
        this.requests.clear();
        this.endless = null;
        this.unavailable = false;
    }

    public List<ChatRequest> requests() {
        return List.copyOf(this.requests);
    }

    @Override
    public ChatResponse doChat(ChatRequest request) {
        this.requests.add(request);
        if (this.unavailable) {
            throw new InternalServerException("the scripted model is unavailable");
        }
        var message = this.endless != null ? this.endless : this.script.remove();
        return ChatResponse.builder().aiMessage(message).build();
    }
}
