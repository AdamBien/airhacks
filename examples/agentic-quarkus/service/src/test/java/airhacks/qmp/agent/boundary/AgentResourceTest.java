package airhacks.qmp.agent.boundary;

import static airhacks.qmp.agent.Requirement.Rn.*;
import static airhacks.qmp.agent.control.ScriptedModel.toolRequest;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import airhacks.qmp.agent.Requirement;
import airhacks.qmp.agent.control.LogCapture;
import airhacks.qmp.agent.control.ScriptedModel;
import dev.langchain4j.data.message.AiMessage;
import io.quarkus.test.common.http.TestHTTPResource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;

@QuarkusTest
class AgentResourceTest {

    static final String COUNT_DUKE = """
            {"text":"duke"}""";
    static final String DIVIDE_BY_ZERO = """
            {"firstNumber":1,"secondNumber":0,"operation":"DIVIDE"}""";

    @TestHTTPResource("/agent")
    URI agent;

    @Inject
    ScriptedModel model;

    LogCapture log;

    @BeforeEach
    void captureTheLog() {
        this.log = LogCapture.ofStepLog();
    }

    @AfterEach
    void releaseTheLog() {
        this.log.close();
    }

    enum Script {
        TOOL_THEN_ANSWER(model -> model.replies(toolRequest("count-characters", COUNT_DUKE), AiMessage.from("duke has 4 characters"))),
        DIRECT_ANSWER(model -> model.replies(AiMessage.from("Paris"))),
        REJECTION_THEN_ANSWER(model -> model.replies(toolRequest("calculate", DIVIDE_BY_ZERO), AiMessage.from("a division by zero has no result"))),
        ENDLESS_TOOL_USE(model -> model.repliesEndlessly(toolRequest("get-current-time", "{}"))),
        UNAVAILABLE(ScriptedModel::isUnavailable);

        Consumer<ScriptedModel> preparation;

        Script(Consumer<ScriptedModel> preparation) {
            this.preparation = preparation;
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("askQuestionCases")
    void askQuestion(Requirement.Rn requirement, Script script, String question, int status, String body, String logged) throws Exception {
        script.preparation.accept(this.model);
        var response = ask(question);
        assertEquals(status, response.statusCode(), message(requirement));
        assertEquals(body, response.body(), message(requirement));
        assertTrue(this.log.content().contains(logged), message(requirement) + " but the log was: " + this.log.content());
    }

    static Stream<Arguments> askQuestionCases() {
        return Stream.of(
                arguments(R1_1, Script.TOOL_THEN_ANSWER, "How long is duke?", 200, "duke has 4 characters", ""),
                arguments(R1_2, Script.TOOL_THEN_ANSWER, "How long is duke?", 200, "duke has 4 characters",
                        "step: tool=count-characters inputs=" + COUNT_DUKE + " outcome=4"),
                arguments(R1_3, Script.DIRECT_ANSWER, "What is the capital of France?", 200, "Paris", ""),
                arguments(R1_4, Script.DIRECT_ANSWER, "What is the capital of France?", 200, "Paris", "the agent used no tool"),
                arguments(R1_5, Script.REJECTION_THEN_ANSWER, "What is 1 divided by 0?", 200, "a division by zero has no result",
                        "step: tool=calculate inputs=" + DIVIDE_BY_ZERO + " outcome=division by zero"),
                arguments(R1_7, Script.ENDLESS_TOOL_USE, "What time is it?", 422, "no answer was reached within 10 steps", ""),
                arguments(R1_8, Script.UNAVAILABLE, "What time is it?", 503, "the question cannot be answered right now", ""),
                arguments(R1_9, Script.DIRECT_ANSWER, "   ", 400, "the question is missing or blank", ""));
    }

    @Test
    @Requirement(R1_3)
    void aDirectAnswerTakesNoStep() throws Exception {
        Script.DIRECT_ANSWER.preparation.accept(this.model);
        ask("What is the capital of France?");
        assertEquals(1, this.model.requests().size(), message(R1_3));
        assertFalse(this.log.content().contains("step:"), message(R1_3));
    }

    @Test
    @Requirement(R1_6)
    void theAgentLearnsOfARejectionAndContinues() throws Exception {
        Script.REJECTION_THEN_ANSWER.preparation.accept(this.model);
        ask("What is 1 divided by 0?");
        var requests = this.model.requests();
        assertEquals(2, requests.size(), message(R1_6));
        assertTrue(requests.get(1).messages().toString().contains("division by zero"), message(R1_6));
    }

    @Test
    @Requirement(R1_10)
    void aQuestionKnowsNothingOfAnEarlierOne() throws Exception {
        this.model.replies(AiMessage.from("Paris"), AiMessage.from("Berlin"));
        ask("What is the capital of France?");
        ask("What is the capital of Germany?");
        var second = this.model.requests().get(1).messages().toString();
        assertTrue(second.contains("Germany"), message(R1_10));
        assertFalse(second.contains("France"), message(R1_10));
    }

    HttpResponse<String> ask(String question) throws IOException, InterruptedException {
        var request = HttpRequest.newBuilder(this.agent)
                .header("Content-Type", "text/plain")
                .POST(HttpRequest.BodyPublishers.ofString(question))
                .build();
        try (var client = HttpClient.newHttpClient()) {
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        }
    }

    static String message(Requirement.Rn requirement) {
        return requirement + " — " + requirement.statement();
    }
}
