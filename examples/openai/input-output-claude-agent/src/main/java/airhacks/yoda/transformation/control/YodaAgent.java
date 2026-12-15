package airhacks.yoda.transformation.control;

import module java.base;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.openai.responses.okhttp.OpenAIResponsesOkHttpClient;
import com.openai.models.responses.Response;
import com.openai.models.responses.ResponseFunctionToolCall;
import com.openai.models.responses.ResponseInputItem;
import airhacks.yoda.files.control.FileTools;
import airhacks.yoda.transformation.entity.Files2Transform;

public interface YodaAgent {

    /// Reading and writing takes two turns and the answer a third one. The limit stops a model which keeps calling tools.
    int MAX_TURNS = 10;

    static void transform(Path workingDirectory, Files2Transform files) {
        var client = OpenAIResponsesOkHttpClient.fromEnv();
        try {
            var request = AgentDefinition.request().input(files.asInstruction());
            for (var turn = 0; turn < MAX_TURNS; turn++) {
                var response = client.responses().create(request.build());
                if (turn == 0) {
                    IO.println("response: " + response.idOrThrow());
                }
                text(response).ifPresent(IO::println);
                var results = execute(workingDirectory, response);
                if (results.isEmpty()) {
                    return;
                }
                // the conversation so far is stored with the previous response, only the tool results are sent
                request.previousResponseId(response.idOrThrow()).inputOfResponse(results);
            }
            throw new IllegalStateException("no final answer after %d turns".formatted(MAX_TURNS));
        } finally {
            client.close();
        }
    }

    static Optional<String> text(Response response) {
        var text = response.outputOrThrow().stream()
                .flatMap(item -> item.message().stream())
                .flatMap(message -> message.contentOrThrow().stream())
                .flatMap(content -> content.outputText().stream())
                .map(outputText -> outputText.textOrThrow())
                .collect(Collectors.joining());
        return Optional.of(text).filter(Predicate.not(String::isBlank));
    }

    /// A response without tool calls yields no results: the model has given its final answer.
    static List<ResponseInputItem> execute(Path workingDirectory, Response response) {
        return response.outputOrThrow().stream()
                .flatMap(item -> item.functionCall().stream())
                .map(call -> execute(workingDirectory, call))
                .toList();
    }

    static ResponseInputItem execute(Path workingDirectory, ResponseFunctionToolCall call) {
        IO.println("tool: " + call.nameOrThrow());
        return ResponseInputItem.ofFunctionCallOutput(ResponseInputItem.FunctionCallOutput.builder()
                .callId(call.callIdOrThrow())
                .output(result(workingDirectory, call.nameOrThrow(), call.argumentsOrThrow()))
                .build());
    }

    static String result(Path workingDirectory, String tool, String arguments) {
        try {
            return invoke(workingDirectory, tool, arguments);
        } catch (RuntimeException e) {
            // reported instead of rethrown: the model sees the failure and can correct its call
            return "error: " + e.getMessage();
        }
    }

    static String invoke(Path workingDirectory, String tool, String arguments) {
        var json = parse(arguments);
        return switch (tool) {
            case FileTools.READ_TEXT_FILE ->
                FileTools.readTextFile(workingDirectory, argument(json, AgentDefinition.PATH));
            case FileTools.WRITE_TEXT_FILE ->
                FileTools.writeTextFile(workingDirectory, argument(json, AgentDefinition.PATH),
                        argument(json, AgentDefinition.CONTENT));
            default -> throw new IllegalArgumentException("unknown tool: " + tool);
        };
    }

    static JsonNode parse(String arguments) {
        try {
            return new ObjectMapper().readTree(arguments);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("arguments are not JSON: " + arguments, e);
        }
    }

    static String argument(JsonNode arguments, String name) {
        return Optional.ofNullable(arguments.get(name))
                .filter(JsonNode::isTextual)
                .map(JsonNode::asText)
                .orElseThrow(() -> new IllegalArgumentException("missing string parameter: " + name));
    }
}
