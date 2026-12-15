import module jdk.httpserver;
import org.json.JSONObject;
import airhacks.claudeplain.greetings.control.Claude;

String receivedBody;
Headers receivedHeaders;
String receivedPath;

void main() throws IOException {
    var server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
    server.createContext("/", this::answer);
    server.start();
    var baseUri = URI.create("http://localhost:" + server.getAddress().getPort());
    try {
        requestFollowsTheMessagesApi(baseUri);
        errorResponseIsReported(baseUri);
    } finally {
        server.stop(0);
    }
}

void requestFollowsTheMessagesApi(URI baseUri) {
    var reply = Claude.say(baseUri, "valid-key", "Hello, Claude!");

    assert "Hello, human!".equals(reply.text()) : "expected Hello, human! but got " + reply.text();
    assert "/v1/messages".equals(receivedPath) : "expected /v1/messages but got " + receivedPath;
    assertHeader("x-api-key", "valid-key");
    assertHeader("anthropic-version", "2026-10-21");
    assertHeader("anthropic-beta", "server-side-fallback-2026-07-01");
    assertHeader("content-type", "application/json");

    var body = new JSONObject(receivedBody);
    assert "claude-opus-5-5".equals(body.getString("model")) : "unexpected model " + body.getString("model");
    assert body.getInt("max_tokens") == 16000 : "unexpected max_tokens " + body.getInt("max_tokens");
    assert "default".equals(body.getString("fallbacks")) : "unexpected fallbacks " + body.get("fallbacks");
    var messages = body.getJSONArray("messages");
    assert messages.length() == 1 : "expected 1 message but got " + messages.length();
    var message = messages.getJSONObject(0);
    assert "user".equals(message.getString("role")) : "unexpected role " + message.getString("role");
    assert "Hello, Claude!".equals(message.getString("content")) : "unexpected content " + message.getString("content");
}

void errorResponseIsReported(URI baseUri) {
    try {
        Claude.say(baseUri, "invalid-key", "Hello, Claude!");
        throw new AssertionError("expected exception was not thrown");
    } catch (IllegalStateException expected) {
        var expectedMessage = "HTTP 401: invalid x-api-key (authentication_error)";
        assert expectedMessage.equals(expected.getMessage()) : "expected %s but got %s".formatted(expectedMessage, expected.getMessage());
    }
}

void assertHeader(String name, String expected) {
    var actual = receivedHeaders.getFirst(name);
    assert expected.equals(actual) : "expected header %s=%s but got %s".formatted(name, expected, actual);
}

void answer(HttpExchange exchange) throws IOException {
    receivedPath = exchange.getRequestURI().getPath();
    receivedHeaders = exchange.getRequestHeaders();
    receivedBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    var authorized = "valid-key".equals(receivedHeaders.getFirst("x-api-key"));
    var response = (authorized ? MESSAGE : ERROR).getBytes(StandardCharsets.UTF_8);
    exchange.sendResponseHeaders(authorized ? 200 : 401, response.length);
    try (var out = exchange.getResponseBody()) {
        out.write(response);
    }
}

static String MESSAGE = """
        {
          "id": "msg_1", "type": "message", "role": "assistant", "model": "claude-opus-5-5",
          "content": [{"type": "text", "text": "Hello, human!"}],
          "stop_reason": "end_turn",
          "usage": {"input_tokens": 10, "output_tokens": 5}
        }
        """;

static String ERROR = """
        {"type": "error", "error": {"type": "authentication_error", "message": "invalid x-api-key"}}
        """;
